/*
 * File: sim.scala                                                             *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-05-17 05:36:11 pm                                       *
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
  def nPAdvTimerOffset: Array[String] = Array(
    "h04000000",
    "h04000080"
  )
  def nPTimerOffset: Array[String] = Array(
    "h04000100",
    "h04000140"
  )
  def nGpio32Offset: Array[String] = Array(
    "h04000400",
    "h04000480",
    "h04000500",
    "h04000580"
  )
  def nSpiOffset: Array[String] = Array(
    "h04011000"
  )
  def nSpiSlave: Array[Int] = Array(
    1
  )
  def nSpiFifoDepth: Int = 8
  def nUartOffset: Array[String] = Array(
    "h04011200"
  )
  def nUartFifoDepth: Int = 8
  def nI2cOffset: Array[String] = Array(
    "h04011400"
  )
  def nI2cFifoDepth: Int = 8
  def nScan7sOffset: Array[String] = Array(
    "h04012000"
  )
  def nPs2KeyboardOffset: Array[String] = Array(
    "h04010800"
  )
  def nPs2KeyboardFifoDepth: Int = 8
  def nEthMacOffset: Array[String] = Array(
    "h04080000"
  )
  def hasEthMacFormat: Array[String] = Array("MII", "RMII", "RGMII")
  def nEthMacTxFlowDepth: Int = 32
  def nEthMacTxBuffer: Int = 4
  def nEthMacTxBufferDepth: Int = 1024
  def nEthMacRxFlowDepth: Int = 32
  def nEthMacRxBuffer: Int = 4
  def nEthMacRxBufferDepth: Int = 1024
  def nD32Offset: Array[String] = Array()
  def nD32FifoDepth: Int = 8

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

