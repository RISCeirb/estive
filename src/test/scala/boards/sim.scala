/*
 * File: sim.scala                                                             *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-07-26 07:49:34 am                                       *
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

import herd.io.pltf.{IOPltfParams,IOPltfConfig}


trait BoardSim extends EstiveParams {    
  // ******************************
  //            COMMON
  // ****************************** 
  // ------------------------------
  //            GLOBAL
  // ------------------------------
  def isSim: Boolean = true
  def hasSimMem : Boolean = false
  
  def pcBoot: String = "h04000000"

  // ------------------------------
  //          CORE MAPPING
  // ------------------------------
  def nIOCoreAddrBase: String = "h10000000"
  def nScratchAddrBase: String = "h14000000"
  def nScratchByte: String = "h00000040"
  def nUnCacheAddrBase: String = "h18000000"
  def nUnCacheByte: String = "h08000000"

  // ******************************
  //            CHEPTEL            
  // ******************************
  def pCheptel: Array[CheptelParams]

  // ******************************
  //              DMA
  // ******************************
  def useDma: Boolean = true
  def nDmaAddrBase: String = "h1f000000"
  def nDmaByte: Int = 4
  def nDmaMilkDepth: Int = 4
  def nDmaBufferDepth: Int = 8

  // ******************************
  //              I/Os
  // ******************************
  def pIOPltf: Array[IOPltfParams] = Array(new IOPltfConfig (
    pPort                 = Array(pBus)           ,

    isSim                 = isSim                 ,

    nContext              = nContext              ,
    nAddrBit              = nAddrBit              ,
    nAddrBase             = "h18000000"           ,

    useReqReg             = true                  ,
    nIrqBusBit            = nIrqBusBit            ,
    nPlicOffset           = "h00000000"           ,
    nPlicPrio             = 8                     ,
    nSwIrqOffset          = "h04013000"           ,
    nPAdvTimerOffset      = Array(
      "h04000000",
      "h04000080",
      "h04000100",
      "h04000180",
      "h04000200",
      "h04000280"
    )                                             ,
    nPAdvTimerIrqBus      = Array(
      1, 2, 3, 4, 5, 6
    )                                             ,
    nPTimerOffset         = Array(
      "h04000300",
      "h04000340"
    )                                             ,
    nGpio32Offset         = Array(
      "h04000400",
      "h04000480",
      "h04000500",
      "h04000580"
    )                                             ,
    nSpiOffset            = Array(
      "h04011000"
    )                                             ,
    nSpiSlave             = Array(
      1
    )                                             ,
    nSpiFifoDepth         = 8                     ,
    nUartOffset           = Array(
      "h04011200"
    )                                             ,
    nUartFifoDepth        = 8                     ,
      nI2cOffset            = Array(
      "h04011400"
    )                                             ,
    nI2cFifoDepth         = 8                     ,
      nScan7sOffset         = Array(
      "h04012000"
    )                                             ,
    nPs2KeyboardOffset    = Array(
      "h04010800"
    )                                             ,
    nPs2KeyboardFifoDepth = 8                     ,
      nEthMacOffset         = Array(
      "h04080000"
    )                                             ,
    hasEthMacFormat       = Array(
      "MII", "RMII", "RGMII"
    )                                             ,     
    nEthMacTxFlowDepth    = 32                    ,    
    nEthMacTxBuffer       = 4                     ,    
    nEthMacTxBufferDepth  = 1024                  ,    
    nEthMacRxFlowDepth    = 32                    ,    
    nEthMacRxBuffer       = 4                     ,    
    nEthMacRxBufferDepth  = 1024                  ,    
    nD32Offset            = Array(
      "h04800000"
    )                                             ,    
    nD32FifoDepth         = 8             
  ))

  // ******************************
  //            DISPLAY
  // ******************************
  def useDisplay: Boolean = true
  def nDisplayAddrBase: String = "h1e000000"
  def nDisplayDataByte: Int = 16
  def nDisplayMilkDepth: Int = 16
  def hasDisplayVgaRes: Array[String] = Array(
    "640x480p 60Hz",
    "800x600p 60Hz",
    "1280x720p 60Hz", 
    "1920x1080p 60Hz"
  )
  def nDisplayVgaDepth: Int = 16

  // ******************************
  //           INTERFACE
  // ******************************
  // ------------------------------
  //             ASRAM
  // ------------------------------
  def useASram: Boolean = false
  def nASramAddrBase: String = "h80000000"
  def nASramByte: String = "h00080000"

  // ------------------------------
  //             AXI4
  // ------------------------------
  def useAxi4: Boolean = false
  def nAxi4AddrBase: String = "h80000000"
  def nAxi4Byte: String = "h00080000"

  // ------------------------------
  //              MIG
  // ------------------------------
  def useMig = true
  def nMigAddrBase: String = "h80000000"
  def nMigByte: String = "h08000000"
  def nMigDataByte: Int = 16
  def nMigReqFifoDepth: Int = 8
  def nMigAckFifoDepth: Int = 8
  def nMigReadFifoDepth: Int = 8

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
}
