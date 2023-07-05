/*
 * File: arty-a7-35t.scala                                                     *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-07-05 08:58:56 am                                       *
 * Modified By: Mathieu Escouteloup                                            *
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


package herd.pltf.cheese

import chisel3._
import chisel3.util._


trait BoardArtyA735T extends BoardParams {       
  // ******************************
  //            GLOBAL
  // ******************************
  def debug: Boolean = false
  def pcBoot: String = "04001000"

  // ******************************
  //            MEMORY
  // ******************************
  // ------------------------------
  //             BOOT
  // ------------------------------
  def nBootAddrBase: String = "04000000"
  def nBootByte: String = "00002000"

  // ------------------------------
  //             iROM
  // ------------------------------
  def useiRom: Boolean = true
  def niRomAddrBase: String = "08000000"
  def niRomByte: String = "00010000"

  // ------------------------------
  //             iRAM
  // ------------------------------
  def useiRam: Boolean = true
  def niRamAddrBase: String = "0c000000"
  def niRamByte: String = "00010000" 

  // ------------------------------
  //          CORE MAPPING
  // ------------------------------
  def nIOCoreAddrBase: String = "10000000"
  def nUnCacheAddrBase: String = "18000000"
  def nUnCacheByte: String = "08000000"

  // ******************************
  //              I/Os
  // ******************************
  def nIOPltfAddrBase: String = "18000000"
  def nPlicPrio: Int = 8
  def nGpio: Int = 64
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
  def nEthMac: Int = 1
  def nEthMacRxDepth: Int = 32
  def nEthMacTxDepth: Int = 32

  // ******************************
  //              DMA
  // ******************************
  def useDma: Boolean = true
  def nDmaAddrBase: String = "1f000000"
  def nDmaByte: Int = 8
  def nDmaMb4sDepth: Int = 4
  def nDmaBufferDepth: Int = 8

  // ******************************
  //           INTERFACE
  // ******************************
  // ------------------------------
  //             ASRAM
  // ------------------------------
  def useASram: Boolean = false
  def nASramAddrBase: String = "80000000"
  def nASramByte: String = "00080000"

  // ------------------------------
  //             AXI4
  // ------------------------------
  def useAxi4: Boolean = false
  def nAxi4AddrBase: String = "80000000"
  def nAxi4Byte: String = "00080000"
}

