/*
 * File: herd.scala                                                            *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-01-17 10:16:00 pm                                       *
 * Modified By: Mathieu Escouteloup                                            *
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


package herd.pltf.estive

import chisel3._
import chisel3.util._

import herd.common.gen._
import herd.common.bus._
import herd.common.core._
import herd.common.field._
import herd.common.mem.milk._
import herd.core.aubrac.{Aubrac}
import herd.core.salers.{Salers}
import herd.core.abondance.{Abondance}


class Cheptel (p: CheptelParams) extends Module {
  require ((p.nCore == 1), "Only one core is possible.")

  val io = IO(new Bundle {
    val b_field = if (p.useField) Some(Flipped(Vec(p.nField, new FieldIO(p.nAddrBit, p.nDataBit)))) else None
    val b_pall = if (p.useField) Some(Flipped(new NRsrcIO(p.nHart, p.nField, p.nPart))) else None
    val b_hw = if (p.useHw) Some(MixedVec(
      for (h <- p.pHart) yield {        
        Flipped(new HwCoreIO(p))
      }
    )) else None

    val b_mem = MixedVec(
      for (mp <- p.pMPort) yield {
        new MilkIO(mp)
      }
    )

    val i_irq_lei = if (p.useChamp) Some(Input(Vec(p.nHart, Vec(p.nChampTrapLvl, Bool())))) else None
    val i_irq_lsi = if (p.useChamp) Some(Input(Vec(p.nHart, Vec(p.nChampTrapLvl, Bool())))) else None
    val i_irq_mei = if (!p.useChamp) Some(Input(Vec(p.nHart, Bool()))) else None
    val i_irq_msi = if (!p.useChamp) Some(Input(Vec(p.nHart, Bool()))) else None

    val o_sim = if (p.isSim) Some(MixedVec(
      for (h <- p.pHart) yield {        
        Output(new HartSimBus(h))
      }
    )) else None
    val o_sbe = if (p.isSim) Some(Output(Vec(p.nCommit, new SbeBus(p.nHart, p.nAddrBit, p.nInstrBit, p.nDataBit)))) else None    
  })

  val m_abondance = for (pa <- p.pAbondance) yield {
    val m_abondance = Module(new Abondance(pa))
    m_abondance
  } 
  val m_salers = for (ps <- p.pSalers) yield {
    val m_salers = Module(new Salers(ps))
    m_salers
  } 
  val m_aubrac = for (pa <- p.pAubrac) yield {
    val m_aubrac = Module(new Aubrac(pa))
    m_aubrac
  } 
  
  // ******************************
  //             MEMORY
  // ******************************  
  var m: Int = 0
  for (a <- 0 until p.nAbondance) {
    if (p.pAbondance(a).nIPort > 0) {
      m_abondance(a).io.b_imem.get <> io.b_mem(m)
      m = m + 1
    }
    if (p.pAbondance(a).nDPort > 0) {
      for (dp <- 0 until p.pAbondance(a).nDPort) {
        m_abondance(a).io.b_dmem.get(dp) <> io.b_mem(m)
        m = m + 1
      }      
    }
    if (p.pAbondance(a).nMPort > 0) {
      for (mp <- 0 until p.pAbondance(a).nMPort) {
        m_abondance(a).io.b_mem.get(mp) <> io.b_mem(m)
        m = m + 1
      }      
    }    
  }
  for (s <- 0 until p.nSalers) {
    if (p.pSalers(s).nIPort > 0) {
      m_salers(s).io.b_imem.get <> io.b_mem(m)
      m = m + 1
    }
    if (p.pSalers(s).nDPort > 0) {
      for (dp <- 0 until p.pSalers(s).nDPort) {
        m_salers(s).io.b_dmem.get(dp) <> io.b_mem(m)
        m = m + 1
      }      
    }
    if (p.pSalers(s).nMPort > 0) {
      for (mp <- 0 until p.pSalers(s).nMPort) {
        m_salers(s).io.b_mem.get(mp) <> io.b_mem(m)
        m = m + 1
      }      
    }    
  }
  for (a <- 0 until p.nAubrac) {
    if (p.pAubrac(a).nIPort > 0) {
      m_aubrac(a).io.b_imem.get <> io.b_mem(m)
      m = m + 1
    }
    if (p.pAubrac(a).nDPort > 0) {
      for (dp <- 0 until p.pAubrac(a).nDPort) {
        m_aubrac(a).io.b_dmem.get(dp) <> io.b_mem(m)
        m = m + 1
      }      
    }
    if (p.pAubrac(a).nMPort > 0) {
      for (mp <- 0 until p.pAubrac(a).nMPort) {
        m_aubrac(a).io.b_mem.get(mp) <> io.b_mem(m)
        m = m + 1
      }      
    }    
  }

  // ******************************
  //           INTERRUPTS
  // ******************************  
  if (p.useChamp) {
    var h: Int = 0
    for (a <- 0 until p.nAbondance) {
      for (tl <- 0 until p.pAbondance(a).nChampTrapLvl) {
        m_abondance(a).io.i_irq_lei.get(tl) := io.i_irq_lei.get(h)(tl)
        m_abondance(a).io.i_irq_lsi.get(tl) := io.i_irq_lsi.get(h)(tl)
        h = h + 1
      }
    }
    for (s <- 0 until p.nSalers) {
      for (tl <- 0 until p.pSalers(s).nChampTrapLvl) {
        m_salers(s).io.i_irq_lei.get(tl) := io.i_irq_lei.get(h)(tl)
        m_salers(s).io.i_irq_lsi.get(tl) := io.i_irq_lsi.get(h)(tl)
        h = h + 1
      }
    }
    for (a <- 0 until p.nAubrac) {
      for (tl <- 0 until p.pAubrac(a).nChampTrapLvl) {
        m_aubrac(a).io.i_irq_lei.get(tl) := io.i_irq_lei.get(h)(tl)
        m_aubrac(a).io.i_irq_lsi.get(tl) := io.i_irq_lsi.get(h)(tl)
        h = h + 1
      }
    }
  } else {
    var h: Int = 0
    for (a <- 0 until p.nAbondance) {
      m_abondance(a).io.i_irq_mei.get := io.i_irq_mei.get(h)
      m_abondance(a).io.i_irq_msi.get := io.i_irq_msi.get(h)
      h = h + 1
    }
    for (s <- 0 until p.nSalers) {
      m_salers(s).io.i_irq_mei.get := io.i_irq_mei.get(h)
      m_salers(s).io.i_irq_msi.get := io.i_irq_msi.get(h)
      h = h + 1
    }
    for (a <- 0 until p.nAubrac) {
      m_aubrac(a).io.i_irq_mei.get := io.i_irq_mei.get(h)
      m_aubrac(a).io.i_irq_msi.get := io.i_irq_msi.get(h)
      h = h + 1
    }
  }

  // ******************************
  //               HW
  // ******************************  
  if (p.useHw) {
    var h: Int = 0
    for (a <- 0 until p.nAbondance) {
      m_abondance(a).io.b_hw.get <> io.b_hw.get(h)
      h = h + 1
    }
    for (s <- 0 until p.nSalers) {
      m_salers(s).io.b_hw.get <> io.b_hw.get(h)
      h = h + 1
    }
    for (a <- 0 until p.nAubrac) {
      m_aubrac(a).io.b_hw.get <> io.b_hw.get(h)
      h = h + 1
    }
  }

  // ******************************
  //             FIELD
  // ******************************  
  if (p.useField) {
    var f: Int = 0
    for (a <- 0 until p.nAbondance) {
      m_abondance(a).io.b_pall.get <> io.b_pall.get
      for (fa <- 0 until p.pAbondance(a).nField) {
        m_abondance(a).io.b_field.get(fa) <> io.b_field.get(f)
        f = f + 1
      }
    }
    for (s <- 0 until p.nSalers) {
      m_salers(s).io.b_pall.get <> io.b_pall.get
      for (fs <- 0 until p.pSalers(s).nField) {
        m_salers(s).io.b_field.get(fs) <> io.b_field.get(f)
        f = f + 1
      }
    }
    for (a <- 0 until p.nAubrac) {
      m_aubrac(a).io.b_pall.get <> io.b_pall.get
      for (fa <- 0 until p.pAubrac(a).nField) {
        m_aubrac(a).io.b_field.get(fa) <> io.b_field.get(f)
        f = f + 1
      }
    }
  }

  // ******************************
  //             REPORT
  // ******************************
  def report(ncheptel: Int): Unit = {
    println("******************************")
    println("Cheptel: " + ncheptel)
    println("******************************")
    for (a <- 0 until p.nAbondance) {
      m_abondance(a).report(a)
    }
    for (s <- 0 until p.nSalers) {
      m_salers(s).report(s + p.nAbondance)
    }
    for (a <- 0 until p.nAubrac) {
      m_aubrac(a).report(a + p.nAbondance + p.nSalers)
    }
  }

  // ******************************
  //           SIMULATION
  // ******************************  
  if (p.isSim) {
    var h: Int = 0
    var c: Int = 0
    for (a <- 0 until p.nAbondance) {
      io.o_sim.get(h) := m_abondance(a).io.o_sim.get
      h = h + 1
      for (ca <- 0 until p.pAbondance(a).nCommit) {
        io.o_sbe.get(c) := m_abondance(a).io.o_sbe.get(ca)
        c = c + 1
      }
    }
    for (s <- 0 until p.nSalers) {
      io.o_sim.get(h) := m_salers(s).io.o_sim.get
      h = h + 1      
      for (cs <- 0 until p.pSalers(s).nCommit) {
        io.o_sbe.get(c) := m_salers(s).io.o_sbe.get(cs)
        c = c + 1
      }
    }
    for (a <- 0 until p.nAubrac) {
      io.o_sim.get(h) := m_aubrac(a).io.o_sim.get
      h = h + 1
      for (ca <- 0 until p.pAubrac(a).nCommit) {
        io.o_sbe.get(c) := m_aubrac(a).io.o_sbe.get(ca)
        c = c + 1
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
