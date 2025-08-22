/*
 * File: estive.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-08-21 10:20:50 am                                       *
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

import herd.common.bus._
import herd.common.core.{T4eBus}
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
  require ((!p.useDisplay || (p.nMilkMig > 0)), "MIG interface is necesary to use Display.")
  require ((p.nPlic == 1), "Only one PLIC is possible.")
  for (n0 <- 0 until p.nIdHart.size) {
    for (n1 <- 0 until p.nIdHart.size) {
      if (n0 != n1) {
        require((p.nIdHart(n0) != p.nIdHart(n1)), "Each hart ID must be unique.")
      }
    }
  }
  
  val io = IO(new Bundle {
    val o_pwm = Vec(p.nPAdvTimer, Output(Bool()))
    val b_gpio32 = Vec(p.nGpio32, new BiDirectIO(UInt(32.W)))
    val b_spi = MixedVec((0 until p.nSpi) map {
      s => new SpiIO(p.nSpiSlave(s))
    })
    val b_uart = Vec(p.nUart, new UartIO())
    val b_i2c = MixedVec((0 until p.nI2c) map {
      i => Vec(p.nI2cChannel(i), new I2cIO())
    })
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

    val b_asram = MixedVec((0 until p.nMilkASram) map {
      as => new ASramIO(p.pASram(as))
    })
    val b_axi4 = MixedVec((0 until p.nMilkAxi4) map {
      a4 => new Axi4IO(p.pAxi4(a4))
    })
    val clk_mig = Input(Vec(p.nMilkMig, Clock()))
    val rst_mig = Input(Vec(p.nMilkMig, Bool()))
    val b_mig = MixedVec((0 until p.nMilkMig) map {
      m => new MigIO(p.pMig(m))
    })

    val clk_vdma = if (p.useDisplay) Some(Input(Clock())) else None
    val rst_vdma = if (p.useDisplay) Some(Input(Bool())) else None

    val clk_vga = if (p.useVga) Some(Input(Clock())) else None
    val rst_vga = if (p.useVga) Some(Input(Bool())) else None
    val o_vga_res = if (p.useVga) Some(Output(UInt(RES.NBIT.W))) else None
    val b_vga = if (p.useVga) Some(new VgaIO()) else None

    val o_sim = if (p.isSim) Some(Output(new EstiveSimBus(p))) else None
    val o_t4e = if (p.isSim) Some(Output(Vec(p.nCommit, new T4eBus(p.nHart, p.nAddrBit, p.nInstrBit, p.nDataBit)))) else None

    val o_dbg = if (p.nEthMac > 0) Some(Output(new EthMacDebug())) else None
  })  

  val m_cheptel = Seq.tabulate(p.nCheptel) { ce =>
    val m_cheptel = Module(new Cheptel(p.pCheptel(ce)))
    m_cheptel
  }
  val m_dma = Seq.tabulate(p.nDma) { d =>
    val m_dma = Module(new Dma(p.pDma(d), p.pBus))
    m_dma
  }
  val m_bus = Module(new MilkCrossbar(p.pBusCross))
  val m_mem = Seq.tabulate(p.nMem) { m =>
    val m_mem = Module(new MilkByteRam(p.pMem(m)))
    if (p.aMem(m).rename != "") {
      m_mem.suggestName("m_" + p.aMem(m).rename.toLowerCase())
    }
    m_mem
  }
  val m_io = Seq.tabulate(p.nIOPltf) { i =>
    val m_io = Module(new IOPltf(p.pIOPltf(i)))
    m_io
  }
  val m_display = if (p.useDisplay) Some(Module(new Display(p.pDisplay))) else None
  val m_asram = Seq.tabulate(p.nMilkASram) { as =>
    val m_asram = Module(new MilkASram(p.pMilkASram(as)))
    m_asram
  }
  val m_axi4 = Seq.tabulate(p.nMilkAxi4) { a4 =>
    val m_axi4 = Module(new MilkAxi4(p.pMilkAxi4(a4)))
    m_axi4
  }
  val m_mig = Seq.tabulate(p.nMilkMig) { m =>
    val m_mig = Module(new MilkMig(p.pMilkMig(m)))
    m_mig
  }

  val w_prnd = if (p.usePRnd) Some(Wire(UInt(p.nPRndBit.W))) else None

  // ******************************
  //              IHC
  // ******************************  
  for (ce <- 0 until p.nCheptel) {
    m_cheptel(ce).io.b_ihc_in := DontCare
    m_cheptel(ce).io.b_ihc_out := DontCare
  }  

  for (ce0 <- 0 until p.nCheptel) {
    for (h00 <- 0 until p.pCheptel(ce0).nHart) {
      for (h01 <- 0 until p.pCheptel(ce0).nIhcInHart(h00)) {
        for (ce1 <- 0 until p.nCheptel) {
          for (h10 <- 0 until p.pCheptel(ce1).nHart) {
            for (h11 <- 0 until p.pCheptel(ce1).nIhcOutHart(h10)) {
              if ((p.pCheptel(ce1).nIdHart(h10) == p.pCheptel(ce0).pIhcIn(h00)(h01).nIdHart) && (p.pCheptel(ce0).nIdHart(h00) == p.pCheptel(ce1).pIhcOut(h10)(h11).nIdHart)) {
                m_cheptel(ce0).io.b_ihc_in(h00)(h01) <> m_cheptel(ce1).io.b_ihc_out(h10)(h11)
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
  var v_mp: Int = 0
  var v_sp: Int = 0

  if (p.useHw) {
    var v_ha: Int = 0
    for (ce <- 0 until p.nCheptel) {
      for (ch <- 0 until p.pCheptel(ce).nHart) {
        m_bus.io.b_hw.get(v_ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
        v_ha = v_ha + 1
      }
    }
  }
  if (p.usePRnd) m_bus.io.i_prnd.get := w_prnd.get

  for (d <- 0 until p.nDma) {
    m_bus.io.b_m(v_mp + 0) <> m_dma(d).io.b_mmilk
    m_bus.io.b_m(v_mp + 1) <> m_dma(d).io.b_smilk
    v_mp = v_mp + 2
  }

  for (ce <- 0 until p.nCheptel) {
    for (cmp <- 0 until p.pCheptel(ce).nMPort) {
      m_bus.io.b_m(v_mp) <> m_cheptel(ce).io.b_mem(cmp)
      v_mp = v_mp + 1
    }
  }

  // ******************************
  //             MEMORY
  // ******************************  
  for (m <- 0 until p.nMem) {
    if (p.useHw) {
      var v_ha: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (ch <- 0 until p.pCheptel(ce).nHart) {
          m_mem(m).io.b_hw.get(v_ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
          v_ha = v_ha + 1
        }
      }
    }
    if (p.usePRnd) m_mem(m).io.i_prnd.get := w_prnd.get
    
    m_mem(m).io.b_port(0) <> m_bus.io.b_s(v_sp + 0)
    m_mem(m).io.b_port(1) <> m_bus.io.b_s(v_sp + 1)
    v_sp = v_sp + 2
  }

  // ******************************
  //              I/O
  // ******************************
  for (iop <- 0 until p.nIOPltf) {
    if (p.useHw) {
      var v_ha: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (ch <- 0 until p.pCheptel(ce).nHart) {
          m_io(iop).io.b_hw.get(v_ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
          v_ha = v_ha + 1
        }
      }
    }

    m_io(iop).io.b_port <> m_bus.io.b_s(v_sp)
    v_sp = v_sp + 1
  }

  if (p.usePRnd) {
    for (iop <- p.nIOPltf - 1 to 0 by -1) {
      if (p.pIOPltf(iop).nPPRng > 0) {
        w_prnd.get := m_io(iop).io.o_prnd.get
      }
      m_io(iop).io.i_prnd.get := w_prnd.get
    }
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

  // GPIO32
  for (iop <- 0 until p.nIOPltf) {
    var v_g32: Int = 0

    for (iop_g32 <- 0 until p.pIOPltf(iop).nGpio32) {
      m_io(iop).io.b_gpio32(iop_g32) <> io.b_gpio32(v_g32)
      v_g32 = v_g32 + 1
    }
  }  

  // PS/2
  for (iop <- 0 until p.nIOPltf) {
    var v_pk: Int = 0

    for (iop_pk <- 0 until p.pIOPltf(iop).nPs2Keyboard) {
      m_io(iop).io.b_ps2_kb(iop_pk) <> io.b_ps2_kb(v_pk)
      v_pk = v_pk + 1
    }
  } 

  // UART
  for (iop <- 0 until p.nIOPltf) {
    var v_u: Int = 0

    for (iop_u <- 0 until p.pIOPltf(iop).nUart) {
      m_io(iop).io.b_uart(iop_u) <> io.b_uart(v_u)
      v_u = v_u + 1
    }
  } 

  // SPI Master
  for (iop <- 0 until p.nIOPltf) {
    var v_s: Int = 0

    for (iop_s <- 0 until p.pIOPltf(iop).nSpi) {
      m_io(iop).io.b_spi(iop_s) <> io.b_spi(v_s)
      v_s = v_s + 1
    }
  } 

  // I2C Master
  for (iop <- 0 until p.nIOPltf) {
    var v_i: Int = 0

    for (iop_i <- 0 until p.pIOPltf(iop).nI2c) {
      m_io(iop).io.b_i2c(iop_i) <> io.b_i2c(v_i)
      v_i = v_i + 1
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
    var v_s7: Int = 0

    for (iop_s7 <- 0 until p.pIOPltf(iop).nScan7s) {
      io.o_seg7(v_s7) := m_io(iop).io.o_seg7(iop_s7)
      v_s7 = v_s7 + 1
    }
  } 

  // Data 32
  for (iop <- 0 until p.nIOPltf) {
    var v_d32: Int = 0

    for (iop_d32 <- 0 until p.pIOPltf(iop).nD32) {
      m_io(iop).io.b_d32(iop_d32) <> io.b_d32(v_d32)
      v_d32 = v_d32 + 1
    }
  } 

  // ******************************
  //            DISPLAY
  // ******************************  
  if (p.useDisplay) {
    if (p.useHw) {
      var v_ha: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (ch <- 0 until p.pCheptel(ce).nHart) {
          m_display.get.io.b_hw.get(v_ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
          v_ha = v_ha + 1        
        }
      }
    } 
    if (p.usePRnd) m_display.get.io.i_prnd.get := w_prnd.get
    
    m_display.get.io.b_port <> m_bus.io.b_s(v_sp)
    v_sp = v_sp + 1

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
  for (d <- 0 until p.nDma) {
    if (p.useHw) {
      var v_ha: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (ch <- 0 until p.pCheptel(ce).nHart) {
          m_dma(d).io.b_hw.get(v_ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
          v_ha = v_ha + 1
        }
      }
    }
    if (p.usePRnd) m_dma(d).io.i_prnd.get := w_prnd.get
    
//    m_io.io.i_dma_irq.get := m_dma.get.io.o_irq
    m_dma(d).io.b_port <> m_bus.io.b_s(v_sp)
    v_sp = v_sp + 1
  }

  // ******************************
  //           INTERFACE
  // ****************************** 
  // ------------------------------
  //             ASRAM
  // ------------------------------
  for (as <- 0 until p.nMilkASram) {
    if (p.useHw) {
      var v_ha: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (ch <- 0 until p.pCheptel(ce).nHart) {
          m_asram(as).io.b_hw.get(v_ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
          v_ha = v_ha + 1
        }
      }
    }
    
    m_asram(as).io.b_milk <> m_bus.io.b_s(v_sp)
    m_asram(as).io.b_asram <> io.b_asram(as)
    v_sp = v_sp + 1
  }

  // ------------------------------
  //              AXI
  // ------------------------------
  for (a4 <- 0 until p.nMilkAxi4) {
    if (p.useHw) {
      var v_ha: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (ch <- 0 until p.pCheptel(ce).nHart) {
          m_axi4(a4).io.b_hw.get(v_ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
          v_ha = v_ha + 1
        }
      }
    }

    m_axi4(a4).io.b_milk <> m_bus.io.b_s(v_sp)
    m_axi4(a4).io.b_axi4 <> io.b_axi4(a4)
    v_sp = v_sp + 1
  }

  // ------------------------------
  //              MIG
  // ------------------------------
  for (m <- 0 until p.nMilkMig) {
    if (p.useHw) {
      var v_ha: Int = 0
      for (ce <- 0 until p.nCheptel) {
        for (ch <- 0 until p.pCheptel(ce).nHart) {
          m_mig(m).io.b_hw.get(v_ha) <> m_cheptel(ce).io.b_hw.get(ch).mem
          v_ha = v_ha + 1
        }
      }
    }

    m_mig(m).io.clk_milk(0) := clock
    m_mig(m).io.rst_milk(0) := reset
    m_mig(m).io.b_milk(0) <> m_bus.io.b_s(v_sp)
    v_sp = v_sp + 1

    m_mig(m).io.clk_mig := io.clk_mig(m)
    m_mig(m).io.rst_mig := io.rst_mig(m)
    m_mig(m).io.b_mig <> io.b_mig(m)
  }

  if ((p.nMilkMig > 0) && p.useDisplay) {
    m_mig(0).io.clk_milk(1) := io.clk_vdma.get
    m_mig(0).io.rst_milk(1) := io.rst_vdma.get
    m_mig(0).io.b_milk(1) <> m_display.get.io.b_milk
  }

  // ******************************
  //               HW
  // ******************************
  if (p.useHw) {
    var v_ha: Int = 0
    for (ce <- 0 until p.nCheptel) {
      for (ch <- 0 until p.pCheptel(ce).nHart) {
        val w_free = Wire(new Bundle {
          val mem = Vec(p.nMem, Bool())
          val iop = Vec(p.nIOPltf, Bool())
          val as = Vec(p.nMilkASram, Bool())
          val a4 = Vec(p.nMilkAxi4, Bool())
          val mig = Vec(p.nMilkMig, Bool())
        })

        for (m <- 0 until p.nMem) {
          w_free.mem(m) := m_mem(m).io.b_hw.get(v_ha).free
        }
        for (iop <- 0 until p.nIOPltf) {
          w_free.iop(iop) := m_io(iop).io.b_hw.get(v_ha).free
        }
        for (as <- 0 until p.nMilkASram) {
          w_free.as(as) := m_asram(as).io.b_hw.get(v_ha).free
        }
        for (a4 <- 0 until p.nMilkAxi4) {
          w_free.a4(a4) := m_axi4(a4).io.b_hw.get(v_ha).free
        }
        for (m <- 0 until p.nMilkMig) {
          w_free.mig(m) := m_mig(m).io.b_hw.get(v_ha).free
        }

        m_cheptel(ce).io.b_hw.get(ch).all.free := true.B
        m_cheptel(ce).io.b_hw.get(ch).mem.free := w_free.asUInt.andR
        v_ha = v_ha + 1
      }
    }
  }

  // ******************************
  //             REPORT
  // ******************************
  println("SIMULATION: " + p.isSim)
  for (c <- 0 until p.nCheptel) {
    m_cheptel(c).report(c)
  }
  println("******************************")
  println("Platform: Estive" )
  m_bus.report("PLATFORM LAST-LEVEL")
  for (m <- 0 until p.nMem) {
    m_mem(m).report(p.aMem(m).rename)
  }
  for (iop <- 0 until p.nIOPltf) {
    m_io(iop).report(iop)
  }  
  if (p.useDisplay) m_display.get.report()
  for (d <- 0 until p.nDma) {
    m_dma(d).report(d)
  }
  for (as <- 0 until p.nMilkASram) {
    m_asram(as).report(as)
  }
  for (a4 <- 0 until p.nMilkAxi4) {
    m_axi4(a4).report(a4)
  }
  for (m <- 0 until p.nMilkMig) {
    m_mig(m).report(m)
  }
  println("******************************")

  // ******************************
  //           SIMULATION
  // ****************************** 
  if (p.nEthMac > 0) io.o_dbg.get := m_io(0).io.o_dbg.get 
  if (p.isSim) {
    // ------------------------------
    //            SIGNALS
    // ------------------------------
    var v_ha: Int = 0
    for (ce <- 0 until p.nCheptel) {
      for (ch <- 0 until p.pCheptel(ce).nHart) {
        io.o_sim.get.hart(v_ha) := m_cheptel(ce).io.o_sim.get(ch)
        v_ha = v_ha + 1
      }
    }

    dontTouch(m_bus.io.b_m)
    dontTouch(m_bus.io.b_s)

    // ------------------------------
    //       EXECUTION TRACKER
    // ------------------------------
    var v_c: Int = 0

    for (ce <- 0 until p.nCheptel) {
      for (cc <- 0 until p.pCheptel(ce).nCommit) {
        io.o_t4e.get(v_c) := m_cheptel(ce).io.o_t4e.get(cc)
        v_c = v_c + 1
      }
    }
  } 
}

object Estive extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Estive(EstiveConfig.Default),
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
