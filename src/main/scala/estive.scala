/*
 * File: estive.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-03-07 03:43:17 pm                                       *
 * Modified By: Mathieu Escouteloup                                            *
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2024 - 2025 HerdWare                                          *
 * -----                                                                       *
 * Description:                                                                *
 */


package herd.pltf.estive

import chisel3._
import chisel3.util._

import herd.common.bus._
import herd.common.core.{SbeBus}
import herd.common.mem.milk._
import herd.common.mem.asram._
import herd.common.mem.axi4._
import herd.common.mem.mig._
import herd.common.mem.ram._
import herd.io.dma._
import herd.io.display._
import herd.io.display.vga.{VgaIO, RES}
import herd.io.periph.uart.{UartIO}
import herd.io.periph.ps2.{Ps2IO}
import herd.io.periph.spi.{SpiIO}
import herd.io.periph.i2c.{I2cIO}
import herd.io.periph.eth.{EthMiiIO,EthMacDebug}
import herd.io.periph.d32.{D32IO}
import herd.io.pltf._


class Estive (p: EstiveParams) extends Module {
  require ((p.nCheptel == 1), "Only one cheptel is possible.")
  require ((!p.useDisplay || p.useMig), "MIG interface is necesary to use Display.")
  require ((p.nPlic == 1), "Only one PLIC is possible.")
  
  val io = IO(new Bundle {
    val o_pwm = Vec(p.nPAdvTimer, Output(Bool()))
    val b_gpio32 = Vec(p.nGpio32, new BiDirectIO(UInt(32.W)))
//    val b_gpio = new BiDirectIO(UInt(p.nGpio.W))
    val b_spi = MixedVec(
      for (s <- 0 until p.nSpi) yield {
        new SpiIO(p.nSpiSlave(s))
      }
    )
    val b_uart = Vec(p.nUart, new UartIO())
    val b_i2c = MixedVec(
      for (i <- 0 until p.nI2c) yield {
        Vec(p.nI2cChannel(i) ,new I2cIO())
      }
    )
    val o_seg7 = Vec(p.nScan7s, Output(Vec(8, Output(UInt(9.W)))))
    val b_ps2_kb = Vec(p.nPs2Keyboard, new Ps2IO())

    val clk_mii_mdio = Input(Vec(p.nEthMac, Clock()))
    val rst_mii_mdio = Input(Vec(p.nEthMac, Bool()))
    val clk_mii_rx = Input(Vec(p.nEthMac, Clock()))
    val rst_mii_rx = Input(Vec(p.nEthMac, Bool()))
    val clk_mii_tx = Input(Vec(p.nEthMac, Clock()))
    val rst_mii_tx = Input(Vec(p.nEthMac, Bool()))
    val b_mii = Vec(p.nEthMac, new EthMiiIO())
    
    val b_d32 = Vec(p.nD32, new D32IO())

    val b_asram = if (p.useASram) Some(new ASramIO(p.pASram)) else None
    val b_axi4 = if (p.useAxi4) Some(new Axi4IO(p.pAxi4)) else None  

    val clk_mig = if (p.useMig) Some(Input(Clock())) else None
    val rst_mig = if (p.useMig) Some(Input(Bool())) else None
    val b_mig = if (p.useMig) Some(new MigIO(p.pMig)) else None   

    val clk_vdma = if (p.useDisplay) Some(Input(Clock())) else None
    val rst_vdma = if (p.useDisplay) Some(Input(Bool())) else None

    val clk_vga = if (p.useVga) Some(Input(Clock())) else None
    val rst_vga = if (p.useVga) Some(Input(Bool())) else None
    val o_vga_res = if (p.useVga) Some(Output(UInt(RES.NBIT.W))) else None
    val b_vga = if (p.useVga) Some(new VgaIO()) else None

    val o_sim = if (p.isSim) Some(Output(new EstiveSimBus(p))) else None
    val o_sbe = if (p.isSim) Some(Output(Vec(p.nCommit, new SbeBus(p.nHart, p.nAddrBit, p.nInstrBit, p.nDataBit)))) else None

    val o_dbg = if (p.nEthMac > 0) Some(Output(new EthMacDebug())) else None
  })  

  val m_cheptel = for (pc <- p.pCheptel) yield {
    val m_cheptel = Module(new Cheptel(pc))
    m_cheptel
  } 
  val m_dma = if (p.useDma) Some(Module(new Dma(p.pDma))) else None
  val m_bus = Module(new MilkCrossbar(p.pBusCross))
  val m_boot = Module(new MilkByteRam(p.pBoot))
  val m_irom = if (p.useiRom) Some(Module(new MilkByteRam(p.piRom))) else None 
  val m_iram = if (p.useiRam) Some(Module(new MilkByteRam(p.piRam))) else None 
  val m_io = for (pio <- p.pIOPltf) yield {
    val m_io = Module(new IOPltf(pio))
    m_io
  } 
  val m_display = if (p.useDisplay) Some(Module(new Display(p.pDisplay))) else None
  val m_asram = if (p.useASram) Some(Module(new MilkASram(p.pMilkASram))) else None 
  val m_axi4 = if (p.useAxi4) Some(Module(new MilkAxi4(p.pMilkAxi4))) else None 
  val m_mig = if (p.useMig) Some(Module(new MilkMig(p.pMilkMig))) else None 

  // ******************************
  //           INTERRUPTS
  // ******************************  
  var v_xirq: Int = 0

  val w_irq_bus = Wire(Vec(p.nIrqBusBit, Bool()))

  for (ib <- 0 until p.nIrqBusBit) {
    w_irq_bus(ib) := 0.B
  }

  for (ce <- 0 until p.nCheptel) {
    m_cheptel(ce).io.i_irq_sw := 0.U
    m_cheptel(ce).io.i_irq_ext := 0.U
    for (iop <- 0 until p.nIOPltf) {
      if (p.pIOPltf(iop).useSwIrq) {
        m_cheptel(ce).io.i_irq_sw := m_io(iop).io.o_irq_sw.get(v_xirq + p.pCheptel(ce).nContext - 1, v_xirq)
      } 
      if (p.pIOPltf(iop).usePlic) {
        m_cheptel(ce).io.i_irq_ext := m_io(iop).io.o_irq_ext.get(v_xirq + p.pCheptel(ce).nContext - 1, v_xirq)
      }      
    }

    v_xirq = v_xirq + p.pCheptel(ce).nContext

    m_cheptel(ce).io.i_irq_bus := w_irq_bus
  } 
  
  // ******************************
  //        BUS INTERCONNECT
  // ******************************  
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
  for (iop <- 0 until p.nIOPltf) {
    if (p.useHw) {
      var ha: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (ch <- 0 until p.pCheptel(ce).nHart) {
          m_io(iop).io.b_hw.get(ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
          ha = ha + 1        
        }
      }
    }  

    m_io(iop).io.b_port <> m_bus.io.b_s(sp)
    sp = sp + 1  
  } 

  // PLIC / IRQ
  for (ib <- 0 until p.nIrqBusBit) {
    for (iop <- 0 until p.nIOPltf) {
      when (m_io(iop).io.o_irq_bus(ib)) {
        w_irq_bus(ib) := true.B
      }
    }
  }

  for (iop <- 0 until p.nIOPltf) {
    if (p.pIOPltf(iop).usePlic) {
      m_io(iop).io.i_irq_bus.get := w_irq_bus
    }
  }

//  // GPIO
//  val w_gpio_eno = Wire(Vec(p.nGpio, Bool()))
//  val w_gpio_out = Wire(Vec(p.nGpio, Bool()))
//
//  for (iop <- 0 until p.nIOPltf) {
//    var g: Int = 0
//    
//    if (p.pIOPltf(iop).nGpio > 0) {
//      for (iop_g <- 0 until p.pIOPltf(iop).nGpio) {
//        w_gpio_eno(g + iop_g) := m_io(iop).io.b_gpio.eno(iop_g)
//        w_gpio_out(g + iop_g) := m_io(iop).io.b_gpio.out(iop_g)
//      }
//
//      io.b_gpio.eno := w_gpio_eno.asUInt
//      io.b_gpio.out := w_gpio_out.asUInt
//      m_io(iop).io.b_gpio.in := io.b_gpio.in(g + p.pIOPltf(iop).nGpio - 1, g)
//
//      g = g + p.pIOPltf(iop).nGpio
//    }
//  }  

  // GPIO32
  for (iop <- 0 until p.nIOPltf) {
    var g32: Int = 0

    for (iop_g32 <- 0 until p.pIOPltf(iop).nGpio32) {
      m_io(iop).io.b_gpio32(iop_g32) <> io.b_gpio32(g32)
      g32 = g32 + 1
    }
  }  

  // PS/2
  for (iop <- 0 until p.nIOPltf) {
    var pk: Int = 0

    for (iop_pk <- 0 until p.pIOPltf(iop).nPs2Keyboard) {
      m_io(iop).io.b_ps2_kb(iop_pk) <> io.b_ps2_kb(pk)
      pk = pk + 1
    }
  } 

  // UART
  for (iop <- 0 until p.nIOPltf) {
    var u: Int = 0

    for (iop_u <- 0 until p.pIOPltf(iop).nUart) {
      m_io(iop).io.b_uart(iop_u) <> io.b_uart(u)
      u = u + 1
    }
  } 

  // SPI Master
  for (iop <- 0 until p.nIOPltf) {
    var s: Int = 0

    for (iop_s <- 0 until p.pIOPltf(iop).nSpi) {
      m_io(iop).io.b_spi(iop_s) <> io.b_spi(s)
      s = s + 1
    }
  } 

  // I2C Master
  for (iop <- 0 until p.nIOPltf) {
    var i: Int = 0

    for (iop_i <- 0 until p.pIOPltf(iop).nI2c) {
      m_io(iop).io.b_i2c(iop_i) <> io.b_i2c(i)
      i = i + 1
    }
  } 

  // Ethernet MAC
  for (iop <- 0 until p.nIOPltf) {
    var em: Int = 0

    for (iop_em <- 0 until p.pIOPltf(iop).nEthMac) {
      m_io(iop).io.clk_mii_mdio(iop_em) := io.clk_mii_mdio(em)
      m_io(iop).io.rst_mii_mdio(iop_em) := io.rst_mii_mdio(em)
      m_io(iop).io.clk_mii_rx(iop_em) := io.clk_mii_rx(em)  
      m_io(iop).io.rst_mii_rx(iop_em) := io.rst_mii_rx(em)  
      m_io(iop).io.clk_mii_tx(iop_em) := io.clk_mii_tx(em)  
      m_io(iop).io.rst_mii_tx(iop_em) := io.rst_mii_tx(em)  
      m_io(iop).io.b_mii(iop_em) <> io.b_mii(em)
      em = em + 1
    }
  } 

  // PWM
  for (iop <- 0 until p.nIOPltf) {
    var at: Int = 0

    for (iop_at <- 0 until p.pIOPltf(iop).nPAdvTimer) {
      io.o_pwm(at) := m_io(iop).io.o_pwm(iop_at)
      at = at + 1
    }
  } 

  // Scan7s
  for (iop <- 0 until p.nIOPltf) {
    var s7: Int = 0

    for (iop_s7 <- 0 until p.pIOPltf(iop).nScan7s) {
      io.o_seg7(s7) := m_io(iop).io.o_seg7(iop_s7)
      s7 = s7 + 1
    }
  } 

  // Data 32
  for (iop <- 0 until p.nIOPltf) {
    var d32: Int = 0

    for (iop_d32 <- 0 until p.pIOPltf(iop).nD32) {
      m_io(iop).io.b_d32(iop_d32) <> io.b_d32(d32)
      d32 = d32 + 1
    }
  } 

  // ******************************
  //            DISPLAY
  // ******************************  
  if (p.useDisplay) {
    if (p.useHw) {
      var ha: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (ch <- 0 until p.pCheptel(ce).nHart) {
          m_display.get.io.b_hw.get(ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
          ha = ha + 1        
        }
      }
    } 

    m_display.get.io.b_port <> m_bus.io.b_s(sp)
    sp = sp + 1

    m_display.get.io.clk_vdma := io.clk_vdma.get
    m_display.get.io.rst_vdma := io.rst_vdma.get

    m_display.get.io.clk_vga := io.clk_vga.get
    m_display.get.io.rst_vga := io.rst_vga.get
    io.o_vga_res.get := m_display.get.io.o_vga_res
    m_display.get.io.b_vga <> io.b_vga.get
  }

  // ******************************
  //              DMA
  // ****************************** 
  if (p.useDma) {
    if (p.useHw) {
      var ha: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (ch <- 0 until p.pCheptel(ce).nHart) {
          m_dma.get.io.b_hw.get(ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
          ha = ha + 1        
        }
      }
    }

//    m_io.io.i_dma_irq.get := m_dma.get.io.o_irq
    m_dma.get.io.b_port <> m_bus.io.b_s(sp)
    sp = sp + 1
  }

  // ******************************
  //           INTERFACE
  // ****************************** 
  // ------------------------------
  //             ASRAM
  // ------------------------------
  if (p.useASram) {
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
  //              AXI
  // ------------------------------
  if (p.useAxi4) {
    m_axi4.get.io.b_milk <> m_bus.io.b_s(sp)
    m_axi4.get.io.b_axi4 <> io.b_axi4.get
    sp = sp + 1
  }

  // ------------------------------
  //              MIG
  // ------------------------------
  if (p.useMig) {
    m_mig.get.io.clk_milk(0) := clock
    m_mig.get.io.rst_milk(0) := reset
    m_mig.get.io.b_milk(0) <> m_bus.io.b_s(sp)

    if (p.useDisplay) {
      m_mig.get.io.clk_milk(1) := io.clk_vdma.get
      m_mig.get.io.rst_milk(1) := io.rst_vdma.get
      m_mig.get.io.b_milk(1) <> m_display.get.io.b_milk
    }

    m_mig.get.io.clk_mig := io.clk_mig.get
    m_mig.get.io.rst_mig := io.rst_mig.get
    m_mig.get.io.b_mig <> io.b_mig.get
    sp = sp + 1
  }

  // ******************************
  //               HW
  // ******************************
  if (p.useHw) {
    var ha: Int = 0
    for (ce <- 0 until p.nCheptel) {
      for (ch <- 0 until p.pCheptel(ce).nHart) {
        val w_free = Wire(Vec(5 + p.nIOPltf, Bool()))

        w_free(0) := m_boot.io.b_hw.get(ha).free
        if (p.useiRom) w_free(1) := m_irom.get.io.b_hw.get(ha).free else w_free(1) := true.B
        if (p.useiRam) w_free(2) := m_iram.get.io.b_hw.get(ha).free else w_free(2) := true.B
        for (iop <- 0 until p.nIOPltf) {
          w_free(3 + iop) := m_io(iop).io.b_hw.get(ha).free
        }        
        if (p.useASram) w_free(3 + p.nIOPltf) := m_asram.get.io.b_hw.get(ha).free else w_free(3 + p.nIOPltf) := true.B
        if (p.useDisplay) w_free(4 + p.nIOPltf) := m_display.get.io.b_hw.get(ha).free else w_free(4 + p.nIOPltf) := true.B

        m_cheptel(ce).io.b_hw.get(ch).all.free := true.B
        m_cheptel(ce).io.b_hw.get(ch).mem.free := w_free.asUInt.andR
        ha = ha + 1        
      }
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
  for (iop <- 0 until p.nIOPltf) {
    m_io(iop).report(iop)
  }  
  if (p.useDisplay) m_display.get.report()
  if (p.useDma) m_dma.get.report()
  if (p.useASram) m_asram.get.report()
  if (p.useAxi4) m_axi4.get.report()
  if (p.useMig) m_mig.get.report()
  println("******************************")

  // ******************************
  //           SIMULATION
  // ****************************** 
  if (p.nEthMac > 0) io.o_dbg.get := m_io(0).io.o_dbg.get 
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
