/*
 * File: cheptel.scala                                                         *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-06-16 01:58:32 pm                                       *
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
    val b_mem = MixedVec(
      for (mp <- p.pMPort) yield {
        new MilkIO(mp)
      }
    )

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

    val o_sim = if (p.isSim) Some(MixedVec(
      for (h <- p.pHart) yield {        
        Output(new HartSimBus(h))
      }
    )) else None
    val o_sbe = if (p.isSim) Some(Output(Vec(p.nCommit, new SbeBus(p.nHart, p.nAddrBit, p.nInstrBit, p.nDataBit)))) else None    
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

//  val m_core = Seq.tabulate(p.nSalers) { s =>
//    val m_salers = Module(new Salers(p.pSalers(s)))
//    m_salers
//  } ++ Seq.tabulate(p.nAubrac) { a =>
//    val m_aubrac = Module(new Aubrac(p.pAubrac(a)))
//    m_aubrac
//  } ++ Seq.tabulate(p.nBetizu) { b =>
//    val m_betizu = Module(new Betizu(p.pBetizu(b)))
//    m_betizu
//  }
  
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
              if ((p.pCore(c1).nHartId(h10) == p.pCore(c0).pIhcIn(h00)(h01).nHartId) && (p.pCore(c0).nHartId(h00) == p.pCore(c1).pIhcOut(h10)(h11).nHartId)) {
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
        io.o_sbe.get(v_c) := m_core(c).io.o_sbe.get(cc)
        v_c = v_c + 1
      }
    }
  }
}

object Cheptel extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Cheptel(CheptelConfigBase),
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
