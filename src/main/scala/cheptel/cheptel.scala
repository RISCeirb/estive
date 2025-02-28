/*
 * File: cheptel.scala                                                         *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-02-28 08:06:15 am                                       *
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
import herd.core.betizu.{Betizu}
import herd.core.aubrac.{Aubrac}
import herd.core.salers.{Salers}


class Cheptel (p: CheptelParams) extends Module {
  require ((p.nCore == 1), "Only one core is possible.")

  val io = IO(new Bundle {
    val b_mem = MixedVec(
      for (mp <- p.pMPort) yield {
        new MilkIO(mp)
      }
    )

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

  val m_salers = for (ps <- p.pSalers) yield {
    val m_salers = Module(new Salers(ps))
    m_salers
  } 
  val m_aubrac = for (pa <- p.pAubrac) yield {
    val m_aubrac = Module(new Aubrac(pa))
    m_aubrac
  } 
  val m_betizu = for (pb <- p.pBetizu) yield {
    val m_betizu = Module(new Betizu(pb))
    m_betizu
  } 
  
  // ******************************
  //             MEMORY
  // ******************************  
  var v_m: Int = 0
  for (s <- 0 until p.nSalers) {
    if (p.pSalers(s).nIPort > 0) {
      m_salers(s).io.b_imem.get <> io.b_mem(v_m)
      v_m = v_m + 1
    }
    if (p.pSalers(s).nDPort > 0) {
      for (dp <- 0 until p.pSalers(s).nDPort) {
        m_salers(s).io.b_dmem.get(dp) <> io.b_mem(v_m)
        v_m = v_m + 1
      }      
    }
    if (p.pSalers(s).nMPort > 0) {
      for (mp <- 0 until p.pSalers(s).nMPort) {
        m_salers(s).io.b_mem.get(mp) <> io.b_mem(v_m)
        v_m = v_m + 1
      }      
    }    
  }

  for (a <- 0 until p.nAubrac) {
    if (p.pAubrac(a).nIPort > 0) {
      m_aubrac(a).io.b_imem.get <> io.b_mem(v_m)
      v_m = v_m + 1
    }
    if (p.pAubrac(a).nDPort > 0) {
      for (dp <- 0 until p.pAubrac(a).nDPort) {
        m_aubrac(a).io.b_dmem.get(dp) <> io.b_mem(v_m)
        v_m = v_m + 1
      }      
    }
    if (p.pAubrac(a).nMPort > 0) {
      for (mp <- 0 until p.pAubrac(a).nMPort) {
        m_aubrac(a).io.b_mem.get(mp) <> io.b_mem(v_m)
        v_m = v_m + 1
      }      
    }    
  }

  for (b <- 0 until p.nBetizu) {
    if (p.pBetizu(b).nIPort > 0) {
      m_betizu(b).io.b_imem.get <> io.b_mem(v_m)
      v_m = v_m + 1
    }
    if (p.pBetizu(b).nDPort > 0) {
      for (dp <- 0 until p.pBetizu(b).nDPort) {
        m_betizu(b).io.b_dmem.get(dp) <> io.b_mem(v_m)
        v_m = v_m + 1
      }      
    }
    if (p.pBetizu(b).nMPort > 0) {
      for (mp <- 0 until p.pBetizu(b).nMPort) {
        m_betizu(b).io.b_mem.get(mp) <> io.b_mem(v_m)
        v_m = v_m + 1
      }      
    }    
  }

  // ******************************
  //              IHC
  // ******************************  
  for (s <- 0 until p.nSalers) {
    m_salers(s).io.b_ihc_in := DontCare
    dontTouch(m_salers(s).io.b_ihc_in)
    m_salers(s).io.b_ihc_out := DontCare
    dontTouch(m_salers(s).io.b_ihc_out)
  }  

  for (a <- 0 until p.nAubrac) {
    m_aubrac(a).io.b_ihc_in := DontCare
    dontTouch(m_aubrac(a).io.b_ihc_in)
    m_aubrac(a).io.b_ihc_out := DontCare
    dontTouch(m_aubrac(a).io.b_ihc_out)
  }  

  for (b <- 0 until p.nBetizu) {
    m_betizu(b).io.b_ihc_in := DontCare
    dontTouch(m_betizu(b).io.b_ihc_in)
    m_betizu(b).io.b_ihc_out := DontCare
    dontTouch(m_betizu(b).io.b_ihc_out)
  }  

  // ******************************
  //           INTERRUPTS
  // ******************************  
  var v_xirq: Int = 0

  for (s <- 0 until p.nSalers) {
    m_salers(s).io.i_irq_sw := io.i_irq_sw(v_xirq + p.pSalers(s).nContext - 1, v_xirq)
    m_salers(s).io.i_irq_ext := io.i_irq_ext(v_xirq + p.pSalers(s).nContext - 1, v_xirq)
    m_salers(s).io.i_irq_bus := io.i_irq_bus
    v_xirq = v_xirq + p.pSalers(s).nContext
  }

  for (a <- 0 until p.nAubrac) {
    m_aubrac(a).io.i_irq_sw := io.i_irq_sw(v_xirq + p.pAubrac(a).nContext - 1, v_xirq)
    m_aubrac(a).io.i_irq_ext := io.i_irq_ext(v_xirq + p.pAubrac(a).nContext - 1, v_xirq)
    m_aubrac(a).io.i_irq_bus := io.i_irq_bus
    v_xirq = v_xirq + p.pAubrac(a).nContext
  }

  for (b <- 0 until p.nBetizu) {
    m_betizu(b).io.i_irq_sw := io.i_irq_sw(v_xirq + p.pBetizu(b).nContext - 1, v_xirq)
    m_betizu(b).io.i_irq_ext := io.i_irq_ext(v_xirq + p.pBetizu(b).nContext - 1, v_xirq)
    m_betizu(b).io.i_irq_bus := io.i_irq_bus
    v_xirq = v_xirq + p.pBetizu(b).nContext
  }

  // ******************************
  //             REPORT
  // ******************************
  def report(ncheptel: Int): Unit = {
    println("******************************")
    println("Cheptel: " + ncheptel)
    println("******************************")
    for (s <- 0 until p.nSalers) {
      m_salers(s).report(s)
    }
    for (a <- 0 until p.nAubrac) {
      m_aubrac(a).report(a + p.nSalers)
    }
    for (b <- 0 until p.nBetizu) {
      m_betizu(b).report(b + p.nSalers + p.nAubrac)
    }
  }

  // ******************************
  //           SIMULATION
  // ******************************  
  if (p.isSim) {
    var v_h: Int = 0
    var v_c: Int = 0
    for (s <- 0 until p.nSalers) {
      io.o_sim.get(v_h) := m_salers(s).io.o_sim.get
      v_h = v_h + 1      
      for (cs <- 0 until p.pSalers(s).nCommit) {
        io.o_sbe.get(v_c) := m_salers(s).io.o_sbe.get(cs)
        v_c = v_c + 1
      }
    }
    for (a <- 0 until p.nAubrac) {
      io.o_sim.get(v_h) := m_aubrac(a).io.o_sim.get
      v_h = v_h + 1
      for (ca <- 0 until p.pAubrac(a).nCommit) {
        io.o_sbe.get(v_c) := m_aubrac(a).io.o_sbe.get(ca)
        v_c = v_c + 1
      }
    }
    for (b <- 0 until p.nBetizu) {
      io.o_sim.get(v_h) := m_betizu(b).io.o_sim.get
      v_h = v_h + 1
      for (cb <- 0 until p.pBetizu(b).nCommit) {
        io.o_sbe.get(v_c) := m_betizu(b).io.o_sbe.get(cb)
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
