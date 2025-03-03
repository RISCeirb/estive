/*
 * File: sim.scala                                                             *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-03-03 09:42:42 am                                       *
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

import herd.io.core.pma.{PmaInitParams,PmaInitConfig}
import herd.io.pltf.{IOPltfParams,IOPltfConfig}


trait BoardSim extends EstiveParams {    
  // ******************************
  //            COMMON
  // ****************************** 
  // ------------------------------
  //            GLOBAL
  // ------------------------------
  def isSim: Boolean = true
  def hasSimMem: Boolean = false
  
  def pcBoot: String = "h04000000"

  // ------------------------------
  //          CORE MAPPING
  // ------------------------------
  def nIOCoreAddrBase: String = "h10000000"
  def useCRom: Boolean = true
  def nCRomAddrBase: String = "h14000000"
  def nCRomByte: String = "h00000040"
  def isCRomType: Array[String] = Array("I", "D")
  def useCRam: Boolean = true
  def nCRamAddrBase: String = "h16000000"
  def nCRamByte: String = "h00000040"
  def isCRamType: Array[String] = Array("D")
  def nScratchMemAddrBase: String = "h14000000"
  def nScratchMemByte: String = "h00000040"
  def pPmaInit: Array[PmaInitParams] = Array[PmaInitParams](
    new PmaInitConfig(
      nBase = "h18000000",
      nByte = "h08000000",
      isFixed = true,
      useCache = false
    )
  )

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
    nSwIrqOffset          = "h04000000"           ,
    nPAdvTimerOffset      = Array(
      "h04010000",
      "h04010080",
      "h04010100",
      "h04010180",
      "h04010200",
      "h04010280"
    )                                             ,
    nPAdvTimerIrqBus      = Array(
      1, 2, 3, 4, 5, 6
    )                                             ,
    nPTimerOffset         = Array(
      "h04010c00",
      "h04010c40"
    )                                             ,
    nGpio32Offset         = Array(
      "h04011000",
      "h04011080",
      "h04011100",
      "h04011180"
    )                                             ,
    nSpiOffset            = Array(
      "h04012000"
    )                                             ,
    nSpiSlave             = Array(
      1
    )                                             ,
    nSpiFifoDepth         = 8                     ,
    nUartOffset           = Array(
      "h04012400"
    )                                             ,
    nUartFifoDepth        = 8                     ,
    nI2cOffset            = Array(
      "h04012800",
      "h04012880"
    )                                             ,
    nI2cFifoDepth         = 8                     ,
    nI2cChannel           = Array(
      1, 2
    )                                             ,
    nScan7sOffset         = Array(
      "h04013000"
    )                                             ,
    nPs2KeyboardOffset    = Array(
      "h04013400"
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
