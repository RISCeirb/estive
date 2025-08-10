/*
 * File: cheptel.scala                                                         *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-08-10 08:43:42 am                                       *
 * Modified By: Mathieu Escouteloup                                            *
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2025 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


package herd.pltf.estive

import chisel3._
import chisel3.util._

import herd.common.gen._
import herd.common.bus._
import herd.common.core._
import herd.common.mem.milk._
import herd.core.betizu.{Betizu, BetizuParams}
import herd.core.aubrac.{Aubrac, AubracParams}
import herd.core.salers.{Salers, SalersParams}


class Cheptel (p: CheptelParams) extends Module {
  val io = IO(new Bundle {
    val b_hw = if (p.useHw) Some(MixedVec((0 until p.nHart) map {
      h => Flipped(new HwCoreIO(p.pHart(h)))
    })) else None

    val b_mem = MixedVec((0 until p.nMPort) map {
      m => new MilkIO(p.pMPort(m))
    })

    val b_ihc_in = MixedVec((0 until p.nHart) map { 
      h0 => MixedVec((0 until p.nIhcInHart(h0)) map { 
        h1 => Flipped(new GenRVIO(p, UInt(0.W), UInt((p.pIhcIn(h0)(h1).nDataByte * 8).W))) 
      })
    })
    val b_ihc_out = MixedVec((0 until p.nHart) map { 
      h0 => MixedVec((0 until p.nIhcOutHart(h0)) map { 
        h1 => new GenRVIO(p, UInt(0.W), UInt((p.pIhcOut(h0)(h1).nDataByte * 8).W)) 
      })
    })

    val i_irq_sw = Input(UInt(p.nContext.W))
    val i_irq_ext = Input(UInt(p.nContext.W))
    val i_irq_bus = Input(Vec(p.nIrqBusBit, Bool()))

    val o_sim = if (p.isSim) Some(MixedVec((0 until p.nHart) map {
      h => Output(new HartSimBus(p.pHart(h)))
    })) else None
    val o_t4e = if (p.isSim) Some(Output(Vec(p.nCommit, new T4eBus(p.nHart, p.nAddrBit, p.nInstrBit, p.nDataBit)))) else None
  })

  val m_core = Seq.tabulate(p.nCore) { c =>
    p.pCore(c).name match {
      case "Aubrac" => {
        val m_core = Module(new Aubrac(p.pCore(c).asInstanceOf[AubracParams]))
        m_core
      }
      case "Betizu" => {
        val m_core = Module(new Betizu(p.pCore(c).asInstanceOf[BetizuParams]))
        m_core
      }
      case "Salers" => {
        val m_core = Module(new Salers(p.pCore(c).asInstanceOf[SalersParams]))
        m_core
      }
    }
  }
  
  // ******************************
  //             MEMORY
  // ******************************  
  var v_m: Int = 0
  for (c <- 0 until p.nCore) {
    if (p.pCore(c).nIPort > 0) {
      m_core(c).io.b_imem.get <> io.b_mem(v_m)
      v_m = v_m + 1
    }
    if (p.pCore(c).nDPort > 0) {
      for (dp <- 0 until p.pCore(c).nDPort) {
        m_core(c).io.b_dmem.get(dp) <> io.b_mem(v_m)
        v_m = v_m + 1
      }      
    }
    if (p.pCore(c).nMPort > 0) {
      for (mp <- 0 until p.pCore(c).nMPort) {
        m_core(c).io.b_mem.get(mp) <> io.b_mem(v_m)
        v_m = v_m + 1
      }      
    }    
  }

  // ******************************
  //              IHC
  // ******************************  
  for (c <- 0 until p.nCore) {
    m_core(c).io.b_ihc_in(0) <> io.b_ihc_in(c)
    m_core(c).io.b_ihc_out(0) <> io.b_ihc_out(c)
  }  

  for (c0 <- 0 until p.nCore) {
    for (h00 <- 0 until p.pCore(c0).nHart) {
      for (h01 <- 0 until p.pCore(c0).nIhcInHart(h00)) {
        for (c1 <- 0 until p.nCore) {
          for (h10 <- 0 until p.pCore(c1).nHart) {
            for (h11 <- 0 until p.pCore(c1).nIhcOutHart(h10)) {
              if ((p.pCore(c1).nIdHart(h10) == p.pCore(c0).pIhcIn(h00)(h01).nIdHart) && (p.pCore(c0).nIdHart(h00) == p.pCore(c1).pIhcOut(h10)(h11).nIdHart)) {
                m_core(c0).io.b_ihc_in(h00)(h01) <> m_core(c1).io.b_ihc_out(h10)(h11)
              }
            }
          }
        }
      }
    }
  } 

  // ******************************
  //           INTERRUPTS
  // ******************************  
  var v_xirq: Int = 0

  for (c <- 0 until p.nCore) {
    m_core(c).io.i_irq_sw := io.i_irq_sw(v_xirq + p.pCore(c).nContext - 1, v_xirq)
    m_core(c).io.i_irq_ext := io.i_irq_ext(v_xirq + p.pCore(c).nContext - 1, v_xirq)
    m_core(c).io.i_irq_bus := io.i_irq_bus
    v_xirq = v_xirq + p.pCore(c).nContext
  }

  // ******************************
  //               HW
  // ******************************  
  if (p.useHw) {
    var v_h: Int = 0
    for (s <- 0 until p.nSalers) {
      m_salers(s).io.b_hw.get <> io.b_hw.get(v_h)
      v_h = v_h + 1
    }
    for (a <- 0 until p.nAubrac) {
      m_aubrac(a).io.b_hw.get <> io.b_hw.get(v_h)
      v_h = v_h + 1
    }
  }

  // ******************************
  //             REPORT
  // ******************************
  def report(ncheptel: Int): Unit = {
    println("******************************")
    println("Cheptel: " + ncheptel)
    println("******************************")
    for (c <- 0 until p.nCore) {
      m_core(c).report(c)
    }
  }

  // ******************************
  //           SIMULATION
  // ******************************  
  if (p.isSim) {
    var v_h: Int = 0
    var v_c: Int = 0

    for (c <- 0 until p.nCore) {
      io.o_sim.get(v_h) := m_core(c).io.o_sim.get
      v_h = v_h + 1      
      for (cc <- 0 until p.pCore(c).nCommit) {
        io.o_t4e.get(v_c) := m_core(c).io.o_t4e.get(cc)
        v_c = v_c + 1
      }
    }
  }
}

object Cheptel extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Cheptel(CheptelConfig.Default),
    firtoolOpts = Array.concat(
      Array(
        "--disable-all-randomization",
        "--strip-debug-info",
        "--split-verilog"
      ),
      args
    )      
  )
}
