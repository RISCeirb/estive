/*
 * File: params.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-05-21 10:33:06 pm                                       *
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

import herd.common.mem.milk._
import herd.io.pltf.{IOPltfParams,IOPltfConfig}


trait BoardParams {    
  // ******************************
  //            GLOBAL
  // ******************************
  def isSim: Boolean  
  def hasSimMem : Boolean
  
  def pcBoot: String
  
  // ******************************
  //            MEMORY
  // ******************************
  // ------------------------------
  //             BOOT
  // ------------------------------
  def nBootAddrBase: String
  def nBootByte: String

  // ------------------------------
  //             iROM
  // ------------------------------
  def useiRom: Boolean
  def niRomAddrBase: String
  def niRomByte: String

  // ------------------------------
  //             iRAM
  // ------------------------------
  def useiRam: Boolean
  def niRamAddrBase: String
  def niRamByte: String

  // ------------------------------
  //          CORE MAPPING
  // ------------------------------
  def nIOCoreAddrBase: String
  def nUnCacheAddrBase: String
  def nUnCacheByte: String

  // ******************************
  //              BUS
  // ******************************
  def pBus: MilkParams

  // ******************************
  //              I/Os
  // ******************************
  def pIOPltf: Array[IOPltfParams]
//  def nIOPltfAddrBase: String
//  def nPAdvTimerOffset: Array[String]
//  def nPTimerOffset: Array[String]
//  def nGpio32Offset: Array[String]
//  def nSpiOffset: Array[String]
//  def nSpiSlave: Array[Int]
//  def nSpiFifoDepth: Int
//  def nUartOffset: Array[String]
//  def nUartFifoDepth: Int
//  def nI2cOffset: Array[String]
//  def nI2cFifoDepth: Int
//  def nScan7sOffset: Array[String]
//  def nPs2KeyboardOffset: Array[String]
//  def nPs2KeyboardFifoDepth: Int
//  def nEthMacOffset: Array[String]
//  def hasEthMacFormat: Array[String]
//  def nEthMacTxFlowDepth: Int
//  def nEthMacTxBuffer: Int
//  def nEthMacTxBufferDepth: Int
//  def nEthMacRxFlowDepth: Int
//  def nEthMacRxBuffer: Int
//  def nEthMacRxBufferDepth: Int
//  def nD32Offset: Array[String]
//  def nD32FifoDepth: Int

  // ******************************
  //              DMA
  // ******************************
  def useDma: Boolean
  def nDmaAddrBase: String
  def nDmaByte: Int
  def nDmaMilkDepth: Int
  def nDmaBufferDepth: Int

  // ******************************
  //           INTERFACE
  // ******************************
  // ------------------------------
  //             ASRAM
  // ------------------------------
  def useASram: Boolean
  def nASramAddrBase: String
  def nASramByte: String

  // ------------------------------
  //             AXI4
  // ------------------------------
  def useAxi4: Boolean
  def nAxi4AddrBase: String
  def nAxi4Byte: String
}

