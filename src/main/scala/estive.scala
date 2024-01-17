/*
 * File: estive.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-01-17 10:16:31 pm                                       *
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
import herd.common.core.{SbeBus}
import herd.common.field._
import herd.common.mem.milk._
import herd.common.mem.asram._
import herd.common.mem.axi4._
import herd.common.mem.ram._
import herd.io.dma._
import herd.io.periph.uart.{UartIO}
import herd.io.periph.ps2.{Ps2IO}
import herd.io.periph.spi.{SpiIO}
import herd.io.periph.i2c.{I2cIO}
import herd.io.periph.eth.{EthMiiIO}
import herd.io.periph.d32.{D32IO}
import herd.io.pltf._


class Estive (p: EstiveParams) extends Module {
  require ((p.nCheptel == 1), "Only one cheptel is possible.")
  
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

    val o_sim = if (p.isSim) Some(Output(new EstiveSimBus(p))) else None
    val o_sbe = if (p.isSim) Some(Output(Vec(p.nCommit, new SbeBus(p.nHart, p.nAddrBit, p.nInstrBit, p.nDataBit)))) else None
  })  

  val m_cheptel = for (c <- p.pCheptel) yield {
    val m_cheptel = Module(new Cheptel(c))
    m_cheptel
  } 
  val m_dma = if (p.useDma) Some(Module(new Dma(p.pDma))) else None
  val m_bus = Module(new MilkCrossbar(p.pBusCross))
  val m_boot = Module(new MilkDataRam(p.pBoot))
  val m_irom = if (p.useiRom) Some(Module(new MilkDataRam(p.piRom))) else None 
  val m_iram = if (p.useiRam) Some(Module(new MilkDataRam(p.piRam))) else None 
  val m_io = Module(new IOPltf(p.pIO))
  val m_asram = if (p.useASram) Some(Module(new MilkASram(p.pMilkASram))) else None 
  val m_axi4 = if (p.useAxi4) Some(Module(new MilkAxi4(p.pMilkAxi4))) else None 
  val m_pall = if (p.useField) Some(Module(new Part2Rsrc(1, p.nField, p.nPart, p.nPart))) else None

  // ******************************
  //           INTERRUPTS
  // ******************************  
  if (p.useChamp) {
    var ha: Int = 0
    for (ce <- 0 until p.nCheptel) {
      for (ch <- 0 until p.pCheptel(ce).nHart) {
        for (tl <- 0 until p.pCheptel(ce).nChampTrapLvl) {
          m_cheptel(ce).io.i_irq_lei.get(ch)(tl) := m_io.io.o_irq_lei.get(ha)(tl)
          m_cheptel(ce).io.i_irq_lsi.get(ch)(tl) := m_io.io.o_irq_lsi.get(ha)(tl)
          ha = ha + 1
        }
      }
    }
  } else {
    var ha: Int = 0
    for (ce <- 0 until p.nCheptel) {
      for (ch <- 0 until p.pCheptel(ce).nHart) {
        m_cheptel(ce).io.i_irq_mei.get(ch) := m_io.io.o_irq_mei.get(ha)
        m_cheptel(ce).io.i_irq_msi.get(ch) := m_io.io.o_irq_msi.get(ha)
        ha = ha + 1        
      }
    }
  }

  // ******************************
  //          FIELD SELECT
  // ******************************  
  val m_slct = if (p.useField) Some(Module(new StaticSlct(p.nField, p.nPart, 1))) else None

  if (p.useField) {
    m_pall.get.io.b_part <> m_cheptel(0).io.b_pall.get
    for (f <- 0 until p.nField) {
      m_slct.get.io.i_weight(f) := m_pall.get.io.b_rsrc.weight(f)
    }
  }

  // ******************************
  //              DMA
  // ******************************  
  if (p.useDma) {
    if (p.useField) {
      var f: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (cf <- 0 until p.pCheptel(ce).nField) {
          m_dma.get.io.b_field.get(f) <> m_cheptel(ce).io.b_hw.get(cf)
          f = f + 1        
        }
      }
      m_dma.get.io.i_slct.get := m_slct.get.io.o_slct
    }

    if (p.useHw) {
      var ha: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (ch <- 0 until p.pCheptel(ce).nHart) {
          m_dma.get.io.b_hw.get(ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
          ha = ha + 1        
        }
      }
    }
  }
  
  // ******************************
  //        BUS INTERCONNECT
  // ******************************  
  if (p.useField) {
    var f: Int = 0
    for (ce <- 0 until p.nCheptel) {
      for (cf <- 0 until p.pCheptel(ce).nField) {
        m_bus.io.b_field.get(f) <> m_cheptel(ce).io.b_hw.get(cf)
        f = f + 1        
      }
    }
    m_bus.io.i_slct_req.get := m_slct.get.io.o_slct
    m_bus.io.i_slct_write.get := m_slct.get.io.o_slct
    m_bus.io.i_slct_read.get := m_slct.get.io.o_slct
  }

  if (p.useHw) {
    var ha: Int = 0
    for (ce <- 0 until p.nCheptel) {
      for (ch <- 0 until p.pCheptel(ce).nHart) {
        m_bus.io.b_hw.get(ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
        ha = ha + 1        
      }
    }
  }

  var mp: Int = 0
  var sp: Int = 0

  if (p.useDma) {
    m_bus.io.b_m(mp + 0) <> m_dma.get.io.b_mmilk
    m_bus.io.b_m(mp + 1) <> m_dma.get.io.b_smilk
    mp = mp + 2
  }

  for (ce <- 0 until p.nCheptel) {
    for (cmp <- 0 until p.pCheptel(ce).nMPort) {
      m_bus.io.b_m(mp) <> m_cheptel(ce).io.b_mem(cmp)
      mp = mp + 1
    }
  }

  // ******************************
  //        iROM, iRAM & I/Os
  // ******************************
  // ------------------------------
  //              BOOT
  // ------------------------------
  if (p.useField) {
    var f: Int = 0
    for (ce <- 0 until p.nCheptel) {
      for (cf <- 0 until p.pCheptel(ce).nField) {
        m_boot.io.b_field.get(f) <> m_cheptel(ce).io.b_hw.get(cf)
        f = f + 1        
      }
    }
    m_boot.io.i_slct.get := m_slct.get.io.o_slct
  }

  if (p.useHw) {
    var ha: Int = 0
    for (ce <- 0 until p.nCheptel) {
      for (ch <- 0 until p.pCheptel(ce).nHart) {
        m_boot.io.b_hw.get(ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
        ha = ha + 1        
      }
    }
  }

  m_boot.io.b_port(0) <> m_bus.io.b_s(sp + 0)
  m_boot.io.b_port(1) <> m_bus.io.b_s(sp + 1)
  sp = sp + 2  

  // ------------------------------
  //             iROM
  // ------------------------------
  if (p.useiRom) {
    if (p.useField) {
      var f: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (cf <- 0 until p.pCheptel(ce).nField) {
          m_irom.get.io.b_field.get(f) <> m_cheptel(ce).io.b_hw.get(cf)
          f = f + 1        
        }
      }
      m_irom.get.io.i_slct.get := m_slct.get.io.o_slct
    }

    if (p.useHw) {
      var ha: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (ch <- 0 until p.pCheptel(ce).nHart) {
          m_irom.get.io.b_hw.get(ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
          ha = ha + 1        
        }
      }
    }

    m_irom.get.io.b_port(0) <> m_bus.io.b_s(sp + 0)
    m_irom.get.io.b_port(1) <> m_bus.io.b_s(sp + 1)
    sp = sp + 2
  }

  // ------------------------------
  //             iRAM
  // ------------------------------
  if (p.useiRam) {
    if (p.useField) {
      var f: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (cf <- 0 until p.pCheptel(ce).nField) {
          m_iram.get.io.b_field.get(f) <> m_cheptel(ce).io.b_hw.get(cf)
          f = f + 1        
        }
      }
      m_iram.get.io.i_slct.get := m_slct.get.io.o_slct
    }

    if (p.useHw) {
      var ha: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (ch <- 0 until p.pCheptel(ce).nHart) {
          m_iram.get.io.b_hw.get(ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
          ha = ha + 1        
        }
      }
    }

    m_iram.get.io.b_port(0) <> m_bus.io.b_s(sp + 0)
    m_iram.get.io.b_port(1) <> m_bus.io.b_s(sp + 1)
    sp = sp + 2
  }

  // ------------------------------
  //             I/Os
  // ------------------------------
  if (p.useField) {
    var f: Int = 0
    for (ce <- 0 until p.nCheptel) {
      for (cf <- 0 until p.pCheptel(ce).nField) {
        m_io.io.b_field.get(f) <> m_cheptel(ce).io.b_hw.get(cf)
        f = f + 1        
      }
    }
    m_io.io.i_slct.get := m_slct.get.io.o_slct
  }

  if (p.useHw) {
    var ha: Int = 0
    for (ce <- 0 until p.nCheptel) {
      for (ch <- 0 until p.pCheptel(ce).nHart) {
        m_io.io.b_hw.get(ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
        ha = ha + 1        
      }
    }
  } 
  m_io.io.b_port <> m_bus.io.b_s(sp)
  sp = sp + 1

  // GPIO
  m_io.io.b_gpio <> io.b_gpio

  // DMA
  if (p.useDma) {
    m_io.io.i_dma_irq.get := m_dma.get.io.o_irq
    m_dma.get.io.b_port <> m_bus.io.b_s(sp)
    sp = sp + 1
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
    if (p.useField) {
      m_asram.get.io.i_slct.get := m_slct.get.io.o_slct 
    }

    if (p.useHw) {
      var ha: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (ch <- 0 until p.pCheptel(ce).nHart) {
          m_asram.get.io.b_hw.get(ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
          ha = ha + 1        
        }
      }
    }
  
    m_asram.get.io.b_milk <> m_bus.io.b_s(sp)
    m_asram.get.io.b_asram <> io.b_asram.get
    sp = sp + 1
  }

  // ------------------------------
  //             AXI
  // ------------------------------
  if (p.useAxi4) {
    m_axi4.get.io.b_milk <> m_bus.io.b_s(sp)
    m_axi4.get.io.b_axi4 <> io.b_axi4.get
    sp = sp + 1
  }

  // ******************************
  //               HW
  // ******************************
  if (p.useHw) {
    var ha: Int = 0
    for (ce <- 0 until p.nCheptel) {
      for (ch <- 0 until p.pCheptel(ce).nHart) {
        val w_free = Wire(Vec(5, Bool()))

        w_free(0) := m_boot.io.b_hw.get(ha).free
        if (p.useiRom) w_free(1) := m_irom.get.io.b_hw.get(ha).free else w_free(1) := true.B
        if (p.useiRam) w_free(2) := m_iram.get.io.b_hw.get(ha).free else w_free(2) := true.B
        w_free(3) := m_io.io.b_hw.get(ha).free
        if (p.useASram) w_free(4) := m_asram.get.io.b_hw.get(ha).free else w_free(4) := true.B

        m_cheptel(ce).io.b_hw.get(ch).all.free := true.B
        m_cheptel(ce).io.b_hw.get(ch).mem.free := w_free.asUInt.andR
        ha = ha + 1        
      }
    }
  }

  // ******************************
  //            FIELD
  // ******************************
  if (p.useField) {
    var f: Int = 0
    for (ce <- 0 until p.nCheptel) {
      for (cf <- 0 until p.pCheptel(ce).nField) {
        val w_free = Wire(Vec(2, Bool()))

        if (p.useiRom) w_free(0) := m_irom.get.io.b_field.get(f).free else w_free(0) := true.B
        if (p.useiRam) w_free(1) := m_iram.get.io.b_field.get(f).free else w_free(1) := true.B

        m_cheptel(ce).io.b_field.get(cf).free := w_free.asUInt.andR
        f = f + 1        
      }
    }   

    for (pa <- 0 until p.nPart) {
      m_pall.get.io.b_rsrc.state(pa).free := true.B
    } 
  }

  // ******************************
  //             REPORT
  // ******************************
  for (c <- 0 until p.nCheptel) {
    m_cheptel(c).report(c)
  }
  println("******************************")
  println("Platform: Estive" )
  m_bus.report("PLATFORM LAST-LEVEL")
  m_boot.report("BOOT")  
  if (p.useiRom) m_irom.get.report("iROM") 
  if (p.useiRam) m_iram.get.report("iRAM") 
  m_io.report()
  println("******************************")

  // ******************************
  //           SIMULATION
  // ******************************  
  if (p.isSim) {
    // ------------------------------
    //            SIGNALS
    // ------------------------------
    var ha: Int = 0
    for (ce <- 0 until p.nCheptel) {
      for (ch <- 0 until p.pCheptel(ce).nHart) {
        io.o_sim.get.hart(ha) := m_cheptel(ce).io.o_sim.get(ch)
        ha = ha + 1
      }
    }

    dontTouch(m_bus.io.b_m)
    dontTouch(m_bus.io.b_s)

    // ------------------------------
    //       EXECUTION TRACKER
    // ------------------------------
    var c: Int = 0

    for (ce <- 0 until p.nCheptel) {
      for (cc <- 0 until p.pCheptel(ce).nCommit) {
        io.o_sbe.get(c) := m_cheptel(ce).io.o_sbe.get(cc)
        c = c + 1
      }
    }
  } 
}
