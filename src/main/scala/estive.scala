/*
 * File: estive.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-01-17 10:46:52 am                                       *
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

import herd.common.bus._
import herd.common.core.{EtdBus}
import herd.common.field._
import herd.common.mem.milk._
import herd.common.mem.asram._
import herd.common.mem.axi4._
import herd.common.mem.ram._
import herd.core.aubrac._
import herd.core.salers.{Salers}
import herd.core.abondance.{Abondance}
import herd.io.dma._
import herd.io.periph.uart.{UartIO}
import herd.io.periph.ps2.{Ps2IO}
import herd.io.periph.spi.{SpiIO}
import herd.io.periph.i2c.{I2cIO}
import herd.io.periph.eth.{EthMiiIO}
import herd.io.periph.d32.{D32IO}
import herd.io.pltf._


class Estive (p: EstiveParams) extends Module {
  require ((p.nCore == 1), "Only one core is possible.")
  require ((p.nAubrac < 2), "Only one Aubrac core is possible.")
  require ((p.nSalers < 2), "Only one Salers core is possible.")
  require ((p.nAbondance < 2), "Only one Abondance core is possible.")
  
  val io = IO(new Bundle {
    val b_gpio = Vec(p.nGpio32b, new BiDirectIO(UInt(32.W)))
    val b_ps2_kb = if (p.usePs2Keyboard) Some(new Ps2IO()) else None
    val b_uart = Vec(p.nUart, new UartIO())
    val b_spi = MixedVec(
      for (ps <- p.pIO.pSpi) yield {
        new SpiIO(ps.nSlave)
      }
    )
    val b_i2c = Vec(p.nI2c, new I2cIO())

    val clk_mii_mdio = Input(Vec(p.nEthMac, Clock()))
    val rst_mii_mdio = Input(Vec(p.nEthMac, Bool()))
    val clk_mii_rx = Input(Vec(p.nEthMac, Clock()))
    val rst_mii_rx = Input(Vec(p.nEthMac, Bool()))
    val clk_mii_tx = Input(Vec(p.nEthMac, Clock()))
    val rst_mii_tx = Input(Vec(p.nEthMac, Bool()))
    val b_mii = Vec(p.nEthMac, new EthMiiIO())

    val o_pwm = Vec(p.nPwm, Output(Bool()))
    val b_d32 = Vec(p.nD32, new D32IO())

    val b_asram = if (p.useASram) Some(new ASramIO(p.pASram)) else None
    val b_axi4 = if (p.useAxi4) Some(new Axi4IO(p.pAxi4)) else None    

    val o_dbg = if (p.debug) Some(Output(new EstiveDbgBus(p))) else None
    val o_etd = if (p.debug) Some(Output(Vec(p.nCommit, new EtdBus(p.nHart, p.nAddrBit, p.nInstrBit, p.nDataBit)))) else None
  })  
  val m_aubrac = for (pa <- p.pAubrac) yield {
    val m_aubrac = Module(new Aubrac(pa))
    m_aubrac
  } 
  val m_salers = for (ps <- p.pSalers) yield {
    val m_salers = Module(new Salers(ps))
    m_salers
  } 
  val m_abondance = for (pa <- p.pAbondance) yield {
    val m_abondance = Module(new Abondance(pa))
    m_abondance
  } 
  val m_dma = if (p.useDma) Some(Module(new Dma(p.pDma))) else None
  val m_llcross = Module(new MilkCrossbar(p.pLLCross))
  val m_boot = Module(new MilkDataRam(p.pBoot))
  val m_irom = if (p.useiRom) Some(Module(new MilkDataRam(p.piRom))) else None 
  val m_iram = if (p.useiRam) Some(Module(new MilkDataRam(p.piRam))) else None 
  val m_io = Module(new IOPltf(p.pIO))
  val m_asram = if (p.useASram) Some(Module(new MilkASram(p.pMilkASram))) else None 
  val m_axi4 = if (p.useAxi4) Some(Module(new MilkAxi4(p.pMilkAxi4))) else None 
  val m_pall = if (p.useField) Some(Module(new Part2Rsrc(1, p.nField, p.nPart, p.nPart))) else None

  // ******************************
  //              CORE
  // ******************************  
  // Interrupts
  if (p.useChamp) {
    for (tl <- 0 until p.nChampTrapLvl) {
      if (p.nAbondance > 0) {
        m_abondance(0).io.i_irq_lei.get(tl) := m_io.io.o_irq_lei.get(0)(tl)
        m_abondance(0).io.i_irq_lsi.get(tl) := m_io.io.o_irq_lsi.get(0)(tl)
      } else if (p.nSalers > 0) {
        m_salers(0).io.i_irq_lei.get(tl) := m_io.io.o_irq_lei.get(0)(tl)
        m_salers(0).io.i_irq_lsi.get(tl) := m_io.io.o_irq_lsi.get(0)(tl)
      } else {
        m_aubrac(0).io.i_irq_lei.get(tl) := m_io.io.o_irq_lei.get(0)(tl)
        m_aubrac(0).io.i_irq_lsi.get(tl) := m_io.io.o_irq_lsi.get(0)(tl)
      }
    }
  } else {
    if (p.nAbondance > 0) {
      m_abondance(0).io.i_irq_mei.get := m_io.io.o_irq_mei.get(0)
      m_abondance(0).io.i_irq_msi.get := m_io.io.o_irq_msi.get(0)
    } else if (p.nSalers > 0) {
      m_salers(0).io.i_irq_mei.get := m_io.io.o_irq_mei.get(0)
      m_salers(0).io.i_irq_msi.get := m_io.io.o_irq_msi.get(0)
    } else {
      m_aubrac(0).io.i_irq_mei.get := m_io.io.o_irq_mei.get(0)
      m_aubrac(0).io.i_irq_msi.get := m_io.io.o_irq_msi.get(0)
    }
  }

  // ******************************
  //          FIELD SELECT
  // ******************************  
  val m_slct = if (p.useField) Some(Module(new StaticSlct(p.nField, p.nPart, 1))) else None

  if (p.useField) {
    if (p.nAbondance > 0) {
      m_pall.get.io.b_part <> m_abondance(0).io.b_pall.get
    } else if (p.nSalers > 0) {
      m_pall.get.io.b_part <> m_salers(0).io.b_pall.get
    } else {
      m_pall.get.io.b_part <> m_aubrac(0).io.b_pall.get
    }
    for (f <- 0 until p.nField) {
      m_slct.get.io.i_weight(f) := m_pall.get.io.b_rsrc.weight(f)
    }
  }

  // ******************************
  //              DMA
  // ******************************  
  if (p.useDma) {    
    if (p.nAbondance > 0) {
      if (p.useField) m_dma.get.io.b_field.get <> m_abondance(0).io.b_field.get
      if (p.useHw) m_dma.get.io.b_hw.get(0) <> m_abondance(0).io.b_hw.get.mem
    } else if (p.nSalers > 0) {
      if (p.useField) m_dma.get.io.b_field.get <> m_salers(0).io.b_field.get
      if (p.useHw) m_dma.get.io.b_hw.get(0) <> m_salers(0).io.b_hw.get.mem
    } else {
      if (p.useField) m_dma.get.io.b_field.get <> m_aubrac(0).io.b_field.get
      if (p.useHw) m_dma.get.io.b_hw.get(0) <> m_aubrac(0).io.b_hw.get.mem
    }  
    if (p.useField) m_dma.get.io.i_slct.get := m_slct.get.io.o_slct
  }
  
  // ******************************
  //        BUS INTERCONNECT
  // ******************************  
  var mem: Int = 0
  
  if (p.nAbondance > 0) {
    if (p.useField) m_llcross.io.b_field.get <> m_abondance(0).io.b_field.get
    if (p.useHw) m_llcross.io.b_hw.get(0) <> m_abondance(0).io.b_hw.get.mem
  } else if (p.nSalers > 0) {
    if (p.useField) m_llcross.io.b_field.get <> m_salers(0).io.b_field.get
    if (p.useHw) m_llcross.io.b_hw.get(0) <> m_salers(0).io.b_hw.get.mem
  } else {
    if (p.useField) m_llcross.io.b_field.get <> m_aubrac(0).io.b_field.get
    if (p.useHw) m_llcross.io.b_hw.get(0) <> m_aubrac(0).io.b_hw.get.mem
  }   
  
  if (p.useField) {  
    m_llcross.io.i_slct_req.get := m_slct.get.io.o_slct
    m_llcross.io.i_slct_write.get := m_slct.get.io.o_slct
    m_llcross.io.i_slct_read.get := m_slct.get.io.o_slct
  }

  var v_mllcross: Int = 0

  if (p.useDma) {
    m_llcross.io.b_m(v_mllcross + 0) <> m_dma.get.io.b_mmilk
    m_llcross.io.b_m(v_mllcross + 1) <> m_dma.get.io.b_smilk
    v_mllcross = v_mllcross + 2
  }

  for (a <- 0 until p.nAbondance) {
    if (p.pAbondance(a).useL2) {
      m_llcross.io.b_m(v_mllcross + 0) <> m_abondance(a).io.b_mem.get(0)
      v_mllcross = v_mllcross + 1
    } else {
      m_llcross.io.b_m(v_mllcross + 0) <> m_abondance(a).io.b_imem.get
      v_mllcross = v_mllcross + 1
      if (p.pAbondance(a).useL1D) {
        m_llcross.io.b_m(v_mllcross + 0) <> m_abondance(a).io.b_dmem.get(0)
        v_mllcross = v_mllcross + 1
      } else {
        m_llcross.io.b_m(v_mllcross + 0) <> m_abondance(a).io.b_dmem.get(0)
        m_llcross.io.b_m(v_mllcross + 1) <> m_abondance(a).io.b_dmem.get(1)
        v_mllcross = v_mllcross + 2
      }
    }
  }

  for (s <- 0 until p.nSalers) {
    if (p.pSalers(s).useL2) {
      m_llcross.io.b_m(v_mllcross + 0) <> m_salers(s).io.b_mem.get(0)
      v_mllcross = v_mllcross + 1
    } else {
      m_llcross.io.b_m(v_mllcross + 0) <> m_salers(s).io.b_imem.get
      m_llcross.io.b_m(v_mllcross + 1) <> m_salers(s).io.b_dmem.get(0)
      v_mllcross = v_mllcross + 2
    }
  }

  for (a <- 0 until p.nAubrac) {
    if (p.pAubrac(a).useL2) {
      m_llcross.io.b_m(v_mllcross + 0) <> m_aubrac(a).io.b_mem.get(0)
      v_mllcross = v_mllcross + 1
    } else {
      m_llcross.io.b_m(v_mllcross + 0) <> m_aubrac(a).io.b_imem.get
      m_llcross.io.b_m(v_mllcross + 1) <> m_aubrac(a).io.b_dmem.get(0)
      v_mllcross = v_mllcross + 2
    }      
  }

  // ******************************
  //        iROM, iRAM & I/Os
  // ******************************
  // ------------------------------
  //              BOOT
  // ------------------------------
  if (p.nAbondance > 0) {
    if (p.useField) m_boot.io.b_field.get <> m_abondance(0).io.b_field.get
    if (p.useHw) m_boot.io.b_hw.get(0) <> m_abondance(0).io.b_hw.get.mem
  } else if (p.nSalers > 0) {
    if (p.useField) m_boot.io.b_field.get <> m_salers(0).io.b_field.get
    if (p.useHw) m_boot.io.b_hw.get(0) <> m_salers(0).io.b_hw.get.mem
  } else {
    if (p.useField) m_boot.io.b_field.get <> m_aubrac(0).io.b_field.get
    if (p.useHw) m_boot.io.b_hw.get(0) <> m_aubrac(0).io.b_hw.get.mem
  }  
  if (p.useField) m_boot.io.i_slct.get := m_slct.get.io.o_slct
  m_boot.io.b_port(0) <> m_llcross.io.b_s(mem)
  m_boot.io.b_port(1) <> m_llcross.io.b_s(mem + 1)
  mem = mem + 2  

  // ------------------------------
  //             iROM
  // ------------------------------
  if (p.useiRom) {
    if (p.nAbondance > 0) {
      if (p.useField) m_irom.get.io.b_field.get <> m_abondance(0).io.b_field.get
      if (p.useHw) m_irom.get.io.b_hw.get(0) <> m_abondance(0).io.b_hw.get.mem
    } else if (p.nSalers > 0) {
      if (p.useField) m_irom.get.io.b_field.get <> m_salers(0).io.b_field.get
      if (p.useHw) m_irom.get.io.b_hw.get(0) <> m_salers(0).io.b_hw.get.mem
    } else {
      if (p.useField) m_irom.get.io.b_field.get <> m_aubrac(0).io.b_field.get
      if (p.useHw) m_irom.get.io.b_hw.get(0) <> m_aubrac(0).io.b_hw.get.mem
    }  
    if (p.useField) m_irom.get.io.i_slct.get := m_slct.get.io.o_slct
    m_irom.get.io.b_port(0) <> m_llcross.io.b_s(mem)
    m_irom.get.io.b_port(1) <> m_llcross.io.b_s(mem + 1)
    mem = mem + 2
  }

  // ------------------------------
  //             iRAM
  // ------------------------------
  if (p.useiRam) {
    if (p.nAbondance > 0) {
      if (p.useField) m_iram.get.io.b_field.get <> m_abondance(0).io.b_field.get
      if (p.useHw) m_iram.get.io.b_hw.get(0) <> m_abondance(0).io.b_hw.get.mem
    } else if (p.nSalers > 0) {
      if (p.useField) m_iram.get.io.b_field.get <> m_salers(0).io.b_field.get
      if (p.useHw) m_iram.get.io.b_hw.get(0) <> m_salers(0).io.b_hw.get.mem
    } else {
      if (p.useField) m_iram.get.io.b_field.get <> m_aubrac(0).io.b_field.get
      if (p.useHw) m_iram.get.io.b_hw.get(0) <> m_aubrac(0).io.b_hw.get.mem
    }       
    if (p.useField) m_iram.get.io.i_slct.get := m_slct.get.io.o_slct
    m_iram.get.io.b_port(0) <> m_llcross.io.b_s(mem)
    m_iram.get.io.b_port(1) <> m_llcross.io.b_s(mem + 1)
    mem = mem + 2
  }

  // ------------------------------
  //             I/Os
  // ------------------------------
  if (p.nAbondance > 0) {
    if (p.useField) m_io.io.b_field.get <> m_abondance(0).io.b_field.get
    if (p.useHw) m_io.io.b_hw.get(0) <> m_abondance(0).io.b_hw.get.mem
  } else if (p.nSalers > 0) {
    if (p.useField) m_io.io.b_field.get <> m_salers(0).io.b_field.get
    if (p.useHw) m_io.io.b_hw.get(0) <> m_salers(0).io.b_hw.get.mem
  } else {
    if (p.useField) m_io.io.b_field.get <> m_aubrac(0).io.b_field.get
    if (p.useHw) m_io.io.b_hw.get(0) <> m_aubrac(0).io.b_hw.get.mem
  }    
  if (p.useField) m_io.io.i_slct.get := m_slct.get.io.o_slct  
  m_io.io.b_port <> m_llcross.io.b_s(mem)
  mem = mem + 1

  // GPIO
  m_io.io.b_gpio <> io.b_gpio

  // DMA
  if (p.useDma) {
    m_io.io.i_dma_irq.get := m_dma.get.io.o_irq
    m_dma.get.io.b_port <> m_llcross.io.b_s(mem)
    mem = mem + 1
  }

  // PS/2 Keyboard
  if (p.usePs2Keyboard) m_io.io.b_ps2_kb.get <> io.b_ps2_kb.get

  // UART
  if (p.nUart > 0) m_io.io.b_uart <> io.b_uart

  // SPI Master
  if (p.nSpi > 0) m_io.io.b_spi <> io.b_spi

  // I2C Master
  if (p.nI2c > 0) m_io.io.b_i2c <> io.b_i2c

  // Ethernet MAC
  if (p.nEthMac > 0) {
    m_io.io.clk_mii_mdio := io.clk_mii_mdio
    m_io.io.rst_mii_mdio := io.rst_mii_mdio
    m_io.io.clk_mii_rx := io.clk_mii_rx  
    m_io.io.rst_mii_rx := io.rst_mii_rx  
    m_io.io.clk_mii_tx := io.clk_mii_tx  
    m_io.io.rst_mii_tx := io.rst_mii_tx  
    m_io.io.b_mii <> io.b_mii
  }

  // PWM
  if (p.nPwm > 0) io.o_pwm := m_io.io.o_pwm

  // Data 32
  if (p.nD32 > 0) m_io.io.b_d32 <> io.b_d32

  // ------------------------------
  //             ASRAM
  // ------------------------------
  if (p.useASram) {
    if (p.nAbondance > 0) {
      if (p.useHw) m_asram.get.io.b_hw.get(0) <> m_abondance(0).io.b_hw.get.mem
    } else if (p.nSalers > 0) {
      if (p.useHw) m_asram.get.io.b_hw.get(0) <> m_salers(0).io.b_hw.get.mem
    } else {
      if (p.useHw) m_asram.get.io.b_hw.get(0) <> m_aubrac(0).io.b_hw.get.mem
    }
    if (p.useField) m_asram.get.io.i_slct.get := m_slct.get.io.o_slct    
  
    m_asram.get.io.b_milk <> m_llcross.io.b_s(mem)
    m_asram.get.io.b_asram <> io.b_asram.get
    mem = mem + 1
  }

  // ------------------------------
  //             AXI
  // ------------------------------
  if (p.useAxi4) {
    m_axi4.get.io.b_milk <> m_llcross.io.b_s(mem)
    m_axi4.get.io.b_axi4 <> io.b_axi4.get
    mem = mem + 1
  }

  // ******************************
  //               HW
  // ******************************
  if (p.useHw) {
    val w_free = Wire(Vec(4, Bool()))

    w_free(0) := m_boot.io.b_hw.get(0).free
    if (p.useiRom) w_free(1) := m_irom.get.io.b_hw.get(0).free else w_free(1) := true.B
    if (p.useiRam) w_free(2) := m_iram.get.io.b_hw.get(0).free else w_free(2) := true.B
    w_free(3) := m_io.io.b_hw.get(0).free

    if (p.nAbondance > 0) {
      m_abondance(0).io.b_hw.get.all.free := true.B
      m_abondance(0).io.b_hw.get.mem.free := w_free.asUInt.andR
    } else if (p.nSalers > 0) {
      m_salers(0).io.b_hw.get.all.free := true.B
      m_salers(0).io.b_hw.get.mem.free := w_free.asUInt.andR
    } else {
      m_aubrac(0).io.b_hw.get.all.free := true.B
      m_aubrac(0).io.b_hw.get.mem.free := w_free.asUInt.andR
    }    
  }

  // ******************************
  //            FIELD
  // ******************************
  if (p.useField) {
    for (f <- 0 until p.nField) {
      val w_free = Wire(Vec(2, Bool()))

      if (p.useiRom) w_free(0) := m_irom.get.io.b_field.get(f).free else w_free(0) := true.B
      if (p.useiRam) w_free(1) := m_iram.get.io.b_field.get(f).free else w_free(1) := true.B
      
      if (p.nAbondance > 0) {
        m_abondance(0).io.b_field.get(f).free := m_llcross.io.b_field.get(f).free & m_io.io.b_field.get(f).free & w_free.asUInt.andR
      } else if (p.nSalers > 0) {
        m_salers(0).io.b_field.get(f).free := m_llcross.io.b_field.get(f).free & m_io.io.b_field.get(f).free & w_free.asUInt.andR
      } else {
        m_aubrac(0).io.b_field.get(f).free := m_llcross.io.b_field.get(f).free & m_io.io.b_field.get(f).free & w_free.asUInt.andR
      }
    }

    for (pa <- 0 until p.nPart) {
      m_pall.get.io.b_rsrc.state(pa).free := true.B
    }
  }  

  // ******************************
  //             REPORT
  // ******************************
  for (a <- 0 until p.nAubrac) {
    m_aubrac(a).report(a)
  }
  for (s <- 0 until p.nSalers) {
    m_salers(s).report(s + p.nAubrac)
  }
  for (a <- 0 until p.nAbondance) {
    m_abondance(a).report(a + p.nAubrac + p.nSalers)
  }
  println("******************************")
  println("Platform: Estive" )
  m_llcross.report("PLATFORM LAST-LEVEL")
  m_boot.report("BOOT")  
  if (p.useiRom) m_irom.get.report("iROM") 
  if (p.useiRam) m_iram.get.report("iRAM") 
  m_io.report()
  println("******************************")

  // ******************************
  //             DEBUG
  // ******************************  
  if (p.debug) {
    // ------------------------------
    //            SIGNALS
    // ------------------------------
    for (a <- 0 until p.nAbondance) {
      io.o_dbg.get.hart(a) := m_abondance(a).io.o_dbg.get
    }
    for (s <- 0 until p.nSalers) {
      io.o_dbg.get.hart(p.nAbondance + s) := m_salers(s).io.o_dbg.get
    }
    for (a <- 0 until p.nAubrac) {
      io.o_dbg.get.hart(p.nAbondance + p.nSalers + a) := m_aubrac(a).io.o_dbg.get
    }

    dontTouch(m_llcross.io.b_m)
    dontTouch(m_llcross.io.b_s)

    // ------------------------------
    //       EXECUTION TRACKER
    // ------------------------------
    var e: Int = 0

    for (a <- 0 until p.nAubrac) {
      io.o_etd.get(e) := m_aubrac(a).io.o_etd.get(0)
      e = e + 1
    }

    for (s <- 0 until p.nSalers) {
      for (c <- 0 until p.pSalers(s).nCommit) {
        io.o_etd.get(e) := m_salers(s).io.o_etd.get(c)
        e = e + 1
      }
    }

    for (a <- 0 until p.nAbondance) {
      for (c <- 0 until p.pAbondance(a).nCommit) {
        io.o_etd.get(e) := m_abondance(a).io.o_etd.get(c)
        e = e + 1
      }
    }
  } 
}
