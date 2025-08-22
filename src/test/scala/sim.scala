/*
 * File: sim.scala                                                             *
 * Created Date: 2024-03-28 07:46:20 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-08-21 11:34:07 am                                       *
 * Modified By: Mathieu Escouteloup                                            *
 * Email: mathieu.escouteloup@ims-bordeaux.com                                 *
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2025 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


package herd.pltf.estive

import chisel3._
import chisel3.util._
import chisel3.util.random._

import herd.common.bus._
import herd.common.core.{T4eBus}
import herd.common.gen._
import herd.io.periph.uart.{UartParams, UartConfig}
import herd.io.periph.uart.{UartIO, UartStatusBus, UartConfigBus, UartPortIO, Uart}
import herd.io.periph.ps2.{Ps2IO}
import herd.io.periph.spi.{SpiIO}
import herd.io.periph.i2c.{I2cIO}
import herd.io.periph.eth.{EthMiiIO}
import herd.io.periph.d32.{D32IO}
import herd.io.display.vga.{VgaIO, RES}


class Sim (p: EstiveParams) extends Module {
  def pHostUart: UartParams = UartConfig (
    pGen = new GenConfig (
      isSim = true,

      nHart = 1,

      useHw = false,
      usePlow = false,
      hasPlowExec = false,
      hasPlowHard = "",
      usePlowRnd = false
    ),

    nDataByte = 8,

    useMMap = false,
    nMMapOffset = "",

    nBufferDepth = 8,
    nFilter = 0
  )

  val io = IO(new Bundle {
    val i_clk = Input(Vec(3, Clock()))

    val o_pwm = Vec(p.nPAdvTimer, Output(Bool()))
    val b_gpio32 = Vec(p.nGpio32, new BiDirectIO(UInt(32.W)))
//    val b_gpio = new BiDirectIO(UInt(p.nGpio.W))
    val b_spi = MixedVec(
      for (s <- 0 until p.nSpi) yield {
        new SpiIO(p.nSpiSlave(s))
      }
    )
    val b_i2c = MixedVec(
      for (i <- 0 until p.nI2c) yield {
        Vec(p.nI2cChannel(i) ,new I2cIO())
      }
    )
    val o_seg7 = Vec(p.nScan7s, Output(Vec(8, Output(UInt(9.W)))))
    val b_ps2_kb = Vec(p.nPs2Keyboard, new Ps2IO())
    val b_mii = Vec(p.nEthMac, new EthMiiIO())    
    val b_d32 = Vec(p.nD32, new D32IO())

    val o_vga_res = if (p.useVga) Some(Output(UInt(RES.NBIT.W))) else None
    val b_vga = if (p.useVga) Some(new VgaIO()) else None

    val o_host_uart_status = Vec(p.nUart, Output(new UartStatusBus()))
    val i_host_uart_config = Vec(p.nUart, Input(new UartConfigBus()))
    val b_host_uart_port = Vec(p.nUart, new UartPortIO(pHostUart.pGen, 8))

    val o_sim = Output(new EstiveSimBus(p))
    val o_t4e = Output(Vec(p.nCommit, new T4eBus(p.nHart, p.nAddrBit, p.nInstrBit, p.nDataBit)))
  })

  // ******************************
  //             MODULE
  // ******************************
  val m_estive = Module(new Estive(p))

  // ******************************
  //              I/O
  // ******************************
  for (g32 <- 0 until p.nGpio32) {
    io.b_gpio32(g32) <> m_estive.io.b_gpio32(g32)
    io.b_gpio32(g32).out := m_estive.io.b_gpio32(g32).eno & m_estive.io.b_gpio32(g32).out
  }

//  io.b_gpio <> m_estive.io.b_gpio
//  io.b_gpio.out := m_estive.io.b_gpio.eno & m_estive.io.b_gpio.out
  
  if (p.nPs2Keyboard > 0) m_estive.io.b_ps2_kb <> io.b_ps2_kb
  if (p.nSpi > 0) m_estive.io.b_spi <> io.b_spi  
  if (p.nI2c > 0) m_estive.io.b_i2c <> io.b_i2c 
  for (em <- 0 until p.nEthMac) {
    m_estive.io.b_mii(em) <> io.b_mii(em)

    m_estive.io.clk_mii_mdio(em) := io.i_clk(2)
    m_estive.io.rst_mii_mdio(em) := reset.asBool
    m_estive.io.clk_mii_rx(em) := io.i_clk(0)
    m_estive.io.rst_mii_rx(em) := reset.asBool
    m_estive.io.clk_mii_tx(em) := io.i_clk(0)
    m_estive.io.rst_mii_tx(em) := reset.asBool
  }
  if (p.nPAdvTimer > 0) io.o_pwm := m_estive.io.o_pwm
  if (p.nScan7s > 0) io.o_seg7 := m_estive.io.o_seg7
  if (p.nD32 > 0) m_estive.io.b_d32 <> io.b_d32

  // ******************************
  //            DISPLAY
  // ******************************
  if (p.useVga) {
    m_estive.io.clk_vdma.get := clock 
    m_estive.io.rst_vdma.get := reset 

    m_estive.io.clk_vga.get := clock 
    m_estive.io.rst_vga.get := reset 
    io.o_vga_res.get := m_estive.io.o_vga_res.get
    m_estive.io.b_vga.get <> io.b_vga.get
  }

  // ******************************
  //           INTERFACE
  // ******************************
  // ------------------------------
  //             ASRAM
  // ------------------------------
  for (as <- 0 until p.nMilkASram) {
    val w_long = LFSR(128, seed= Option(BigInt("fedcba9876543210", 16)))   

    m_estive.io.b_asram(as).data.in := w_long
  }

  // ------------------------------
  //             AXI4
  // ------------------------------
  for (a4 <- 0 until p.nMilkAxi4) {
    val r_ar_ready = RegInit(0.B)
    val r_aw_ready = RegInit(0.B)
    val r_dw_ready = RegInit(0.B)

    val w_long = Wire(UInt(128.W))

    w_long := "hfedcba9876543210".U

    r_ar_ready := m_estive.io.b_axi4(a4).ar.valid
    r_aw_ready := m_estive.io.b_axi4(a4).aw.valid
    r_dw_ready := m_estive.io.b_axi4(a4).dw.valid

    m_estive.io.b_axi4(a4) := DontCare

    m_estive.io.b_axi4(a4).ar.ready := r_ar_ready
    m_estive.io.b_axi4(a4).dr.valid := true.B
    m_estive.io.b_axi4(a4).dr.data := w_long
    m_estive.io.b_axi4(a4).aw.ready := r_aw_ready
    m_estive.io.b_axi4(a4).dw.ready := r_dw_ready
    m_estive.io.b_axi4(a4).bw.valid := true.B
  }

  // ------------------------------
  //              MIG
  // ------------------------------
  for (m <- 0 until p.nMilkMig) {
    val r_mig_read = RegInit(0.U(3.W))

    m_estive.io.clk_mig(m) := clock
    m_estive.io.rst_mig(m) := reset

    m_estive.io.b_mig(m).req.ready := true.B
    m_estive.io.b_mig(m).write.ready := true.B
    m_estive.io.b_mig(m).read.valid := (r_mig_read === 0.U)
    m_estive.io.b_mig(m).read.end := true.B
    m_estive.io.b_mig(m).read.data := "h1010101010101010fedcba9876543210".U

    r_mig_read := r_mig_read + 1.U
  }

  // ******************************
  //              HOST
  // ******************************
  if (p.nUart > 0) {
    val m_host_uart = Seq.fill(p.nUart){Module(new Uart(pHostUart))}

    for (u <- 0 until p.nUart) {
      io.o_host_uart_status(u) := m_host_uart(u).io.o_status.get
      m_host_uart(u).io.i_config.get := io.i_host_uart_config(u)
      m_host_uart(u).io.b_port.get <> io.b_host_uart_port(u)
      m_host_uart(u).io.b_uart.rx := m_estive.io.b_uart(u).tx
      m_estive.io.b_uart(u).rx := m_host_uart(u).io.b_uart.tx 
    }
  }

  // ******************************
  //           SIMULATION
  // ******************************  
  // ------------------------------
  //            SIGNALS
  // ------------------------------
  dontTouch(io.i_clk)
  io.o_sim := m_estive.io.o_sim.get

  if (p.nPs2Keyboard > 0) {
    dontTouch(m_estive.io.b_ps2_kb)
  }

  if (p.nMilkASram > 0) {
    dontTouch(m_estive.io.b_asram)
  }

  if (p.nMilkAxi4 > 0) {
    dontTouch(m_estive.io.b_axi4)
  }

  if (p.nMilkMig > 0) {
    dontTouch(m_estive.io.b_mig)
  }

  // ------------------------------
  //       EXECUTION TRACKER
  // ------------------------------
  io.o_t4e := m_estive.io.o_t4e.get  
}
