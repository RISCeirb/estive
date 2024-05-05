/*
 * File: sim.scala                                                             *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-05-03 08:20:10 pm                                       *
 * Modified By: Mathieu Escouteloup                                            *
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2024 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


package herd.pltf.estive

import chisel3._
import chisel3.util._


trait BoardSim extends BoardParams {       
  // ******************************
  //            GLOBAL
  // ******************************
  def isSim: Boolean = true
  def hasSimMem : Boolean = false
  
  def pcBoot: String = "h04000000"

  // ******************************
  //            MEMORY
  // ******************************
  // ------------------------------
  //             BOOT
  // ------------------------------
  def nBootAddrBase: String = "h04000000"
  def nBootByte: String = "h00040000"

  // ------------------------------
  //             iROM
  // ------------------------------
  def useiRom: Boolean = true
  def niRomAddrBase: String = "h08000000"
  def niRomByte: String = "h00040000"

  // ------------------------------
  //             iRAM
  // ------------------------------
  def useiRam: Boolean = true
  def niRamAddrBase: String = "h0c000000"
  def niRamByte: String = "h00040000" 

  // ------------------------------
  //          CORE MAPPING
  // ------------------------------
  def nIOCoreAddrBase: String = "h10000000"
  def nScratchAddrBase: String = "h14000000"
  def nScratchByte: String = "h00000040"
  def nUnCacheAddrBase: String = "h18000000"
  def nUnCacheByte: String = "h08000000"

  // ******************************
  //              I/Os
  // ******************************
  def nIOPltfAddrBase: String = "h18000000"
  def nPlicPrio: Int = 8
  def nGpio: Int = 96
  def nUart: Int = 1
  def nUartDefCycle: Int = 50
  def nUartDepth: Int = 16
  def nPTimer: Int = 2
  def usePs2Keyboard: Boolean = true
  def nSpi: Int = 1
  def nSpiSlave: Array[Int] = Array(1)
  def nSpiFifoDepth: Int = 8
  def nI2c: Int = 1
  def nI2cFifoDepth: Int = 8
  def nPwm: Int = 12
  def nScan7s: Int = 1
  def nEthMac: Int = 1
  def hasEthMacFormat: Array[String] = Array("MII", "RMII", "RGMII")
  def nEthMacTxFlowDepth: Int = 32
  def nEthMacTxBuffer : Int = 2
  def nEthMacTxBufferDepth: Int = 256
  def nEthMacRxFlowDepth: Int = 32
  def nEthMacRxBuffer : Int = 2
  def nEthMacRxBufferDepth: Int = 256
  def nD32: Int = 1
  def nD32Depth: Int = 4

  // ******************************
  //              DMA
  // ******************************
  def useDma: Boolean = true
  def nDmaAddrBase: String = "h1f000000"
  def nDmaByte: Int = 4
  def nDmaMilkDepth: Int = 4
  def nDmaBufferDepth: Int = 8

  // ******************************
  //           INTERFACE
  // ******************************
  // ------------------------------
  //             ASRAM
  // ------------------------------
  def useASram: Boolean = true
  def nASramAddrBase: String = "h80000000"
  def nASramByte: String = "h00080000"

  // ------------------------------
  //             AXI4
  // ------------------------------
  def useAxi4: Boolean = false
  def nAxi4AddrBase: String = "h80000000"
  def nAxi4Byte: String = "h00080000"
}

