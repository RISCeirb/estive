/*
 * File: base.scala                                                            *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-03-03 09:40:18 am                                       *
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

import herd.core.betizu.{BetizuParams,BetizuConfig}
import herd.core.aubrac.{AubracParams,AubracConfig}
import herd.core.salers.{SalersParams,SalersConfig}
import herd.io.core.pma.{PmaInitParams,PmaInitConfig}
import herd.io.pltf.{IOPltfParams,IOPltfConfig}


class EstiveConfigBase extends EstiveParams {
  // ******************************
  //            COMMON
  // ****************************** 
  // ------------------------------
  //            GLOBAL
  // ------------------------------
  def isSim: Boolean = false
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
  def pCheptel: Array[CheptelParams] = Array(
    new CheptelConfig(
      pBetizu = Array[BetizuParams](),
      pAubrac = Array[AubracParams](new AubracConfig(
        // ------------------------------
        //            GLOBAL
        // ------------------------------
        isSim = isSim,

        pcBoot = pcBoot,
        nVendorId = "h00000000",
        nImpId = "h00000000",
        nHartId = Array("h00000000"),
        nAddrBit = 32,
        nDataBit = 32, 

        // ------------------------------
        //           FRONT END
        // ------------------------------
        nFetchBit = 32,
        usePcBranchReg = false,
        useIf1Stage = false,
        useIf2Stage = false,
        nFetchBufferDepth = 2,
        usePreJal = false,
        usePreBr = false,

        // ------------------------------
        //       NEXT-LINE PREDICTOR
        // ------------------------------
        useNlp = true,
        nBtbSet = 8,
        nBtbSetLine = 4,
        useBht = true,
        nBhtSet = 8,
        nBhtSetEntry = 128,
        nBhtBit = 2,
        useRsb = true,
        useRsbSpec = true,
        useRsbSpecReg = true,
        nRsbDepth = 8,
        useNlpInfoReg = false,
        useNlpBack = false,

        // ------------------------------
        //           BACK END
        // ------------------------------
        usePriv = Array("M"),
        useExt = Array("M", "Zifencei"),
        nExStage = 1,
        useMemStage = true,
        useMulMode = "MUL1H1L1",
        nMulAddLevel = 3,
        nClMulXorLevel = 3,
        useMulDivReg = true,
        useBruBranchReg = true,
        useDMemReqBack = false,
        useDMemReqReg = false,
        useDMemReadReg = true,
        useDMemWriteReg = true,
        useGprBypass = true,

        // ------------------------------
        //              I/Os
        // ------------------------------
        nIOAddrBase = nIOCoreAddrBase,
        useIOReqReg = true,
        nMTimerOffset = "h00000000",
        nCTimerOffset = Array(
          "h00000200",
          "h00000240"
        ),
        nCTimerIrqMap = Array(
          16, 17
        ),
        nPmaOffset = "h00000400",
        nPma = 4,
        pPmaInit = pPmaInit,
        nPmaLowBit = 16,
        nHpmOffset = "h00010000",
        isHpmAct = Array("ALL"),
        hasHpmMap = Array(),
        nScratchRegOffset = "h00018000",
        nScratchReg = 8,
        useScratchMem = false,
        nScratchMemAddrBase = nScratchMemAddrBase,
        nScratchMemByte = nScratchMemByte,
        nIhcOffset = "h00020000",
        hasIhcIn = Array(Array()), 
        hasIhcOut = Array(Array()),
        nIrqBusBit = 32,
        nIrqBusMap = Array(),
        
        useCRom = useCRom,
        nCRomAddrBase = nCRomAddrBase,
        nCRomByte = nCRomByte,
        isCRomType = Array("I", "D"),
        useCRam = useCRam,
        nCRamAddrBase = nCRamAddrBase,
        nCRamByte = nCRamByte,
        isCRamType = Array("D"),

        // ------------------------------
        //           L1I CACHE
        // ------------------------------
        useL1I = false,
        nL1INextDataByte = 8,
        nL1INextLatency = 1,

        useL1IPftch = false,
        nL1IPftchEntry = 4,
        nL1IPftchEntryAcc = 1,
        nL1IPftchMemRead = 1,
        nL1IPftchMemWrite = 1,

        nL1IMem = 1,
        nL1IMemReadPort = 1,
        nL1IMemWritePort = 1,

        slctL1IPolicy = "BitPLRU",
        nL1ISet = 4,
        nL1ILine = 4,
        nL1IData = 4,

        // ------------------------------
        //           L1D CACHE
        // ------------------------------
        useL1D = false,
        nL1DNextDataByte = 8,
        nL1DNextLatency = 1,

        useL1DPftch = false,
        nL1DPftchEntry = 4,
        nL1DPftchEntryAcc = 1,
        nL1DPftchMemRead = 1,
        nL1DPftchMemWrite = 1,

        nL1DMem = 1,
        nL1DMemReadPort = 1,
        nL1DMemWritePort = 1,

        slctL1DPolicy = "BitPLRU",
        nL1DSet = 4,
        nL1DLine = 4,
        nL1DData = 4,

        // ------------------------------
        //           L2 CACHE
        // ------------------------------
        useL2 = false,
        nL2NextDataByte = 8,
        useL2ReqReg = true,
        useL2AccReg = false,
        useL2AckReg = false,
        nL2WriteFifoDepth = 2,
        nL2NextFifoDepth = 2,
        nL2NextLatency = 1,

        useL2Pftch = false,
        nL2PftchEntry = 4,
        nL2PftchEntryAcc = 1,
        nL2PftchMemRead = 1,
        nL2PftchMemWrite = 1,

        nL2Mem = 2,
        nL2MemReadPort = 2,
        nL2MemWritePort = 1,

        slctL2Policy = "BitPLRU",
        nL2Set = 4,
        nL2Line = 4,
        nL2Data = 4
      )),
      pSalers = Array[SalersParams]()
    )    
  )

  // ******************************
  //              DMA
  // ******************************
  def useDma: Boolean = true
  def nDmaAddrBase: String = "h1f000000"
  def nDmaByte: Int = 8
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
      "h04012800"
    )                                             ,
    nI2cFifoDepth         = 8                     ,
    nI2cChannel           = Array(
      1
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
    hasEthMacFormat       = Array("RMII")         ,     
    nEthMacTxFlowDepth    = 32                    ,    
    nEthMacTxBuffer       = 4                     ,    
    nEthMacTxBufferDepth  = 1024                  ,    
    nEthMacRxFlowDepth    = 32                    ,    
    nEthMacRxBuffer       = 4                     ,    
    nEthMacRxBufferDepth  = 1024                  ,    
    nD32Offset            = Array()               ,    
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
  def useASram: Boolean = true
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
  def useMig: Boolean = false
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
  def nBootByte: String = "h00002000"

  // ------------------------------
  //             iROM
  // ------------------------------
  def useiRom: Boolean = true
  def niRomAddrBase: String = "h08000000"
  def niRomByte: String = "h00010000"

  // ------------------------------
  //             iRAM
  // ------------------------------
  def useiRam: Boolean = true
  def niRamAddrBase: String = "h0c000000"
  def niRamByte: String = "h00010000" 
}

object EstiveConfigBase extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Estive(new EstiveConfigBase()),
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
