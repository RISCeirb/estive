/*
 * File: WAESP32AB1V200.scala                                                  *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-05-21 10:29:53 pm                                       *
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

import herd.core.aubrac.{AubracParams,AubracConfig}
import herd.core.salers.{SalersParams,SalersConfig}
import herd.core.abondance.{AbondanceParams,AbondanceConfig}
import herd.core.abondance.int.{IntUnitIntf}
import herd.io.pltf.{IOPltfParams,IOPltfConfig}


trait WAESP32AB1V200 extends EstiveParams {
  // ******************************
  //            COMMON
  // ****************************** 
  // ------------------------------
  //            GLOBAL
  // ------------------------------
  def isSim: Boolean 
  def hasSimMem : Boolean  

  def pcBoot: String

  // ------------------------------
  //          CORE MAPPING
  // ------------------------------
  def nIOCoreAddrBase: String
  def nScratchAddrBase: String
  def nScratchByte: String
  def nUnCacheAddrBase: String
  def nUnCacheByte: String

  // ******************************
  //            CHEPTEL
  // ******************************
  def pCheptel: Array[CheptelParams] = Array(
    new CheptelConfig(
      pAubrac = Array[AubracParams](),
      pSalers = Array[SalersParams](),
      pAbondance = Array[AbondanceParams](new AbondanceConfig(
        // ------------------------------
        //            GLOBAL
        // ------------------------------
        isSim = isSim,

        pcBoot = pcBoot,
        nAddrBit = 32,
        nDataBit = 32,    
        
        // ------------------------------
        //            GENERIC
        // ------------------------------
        useHw = true,
    
        // ------------------------------
        //           FRONT END
        // ------------------------------
        nFetchBit = 64,
        useIf1Stage = false,
        useIf2Stage = true,
        nFetchBufferDepth = 8,  
        usePreJal = true,
        usePreBr = true,
    
        // ------------------------------
        //       NEXT-LINE PREDICTOR
        // ------------------------------
        useNlp = true,
        nBtbLine = 8,
        nBhtSet = 8,
        nBhtSetEntry = 128,
        nBhtBit = 2,
        useRsbSpec = true,
        nRsbDepth = 8,
    
        // ------------------------------
        //           BACK END
        // ------------------------------
        usePriv = Array("M"),
        nBackPort = 2,
        nCommit = 2,
        nRobEntry = 32,
        nSpecBranch = 2,
        useIdStage = true,
    
        nIntQueue = 16,
        iIntUnit = Array(
          new IntUnitIntf (
            useAlu = true,
            useBAlu = false,
            useCondAlu = false,
            useAluBypass = true,
            useBru = true,
            useFencei = true,
            useCbo = true,
            useMul = true,
            useClMul = false,
            nMulAddLvl = 4,
            useDiv = false,
            useCsr = false      
          ),
          new IntUnitIntf (
            useAlu = true,
            useBAlu = false,
            useCondAlu = false,
            useAluBypass = false,
            useBru = false,
            useFencei = false,
            useCbo = false,
            useMul = false,
            useClMul = false,
            nMulAddLvl = 3,
            useDiv = true,
            useCsr = true      
          ),
        ),
        useExt = Array("M", "Zifencei", "Zicbo"),
        
        nLoadQueue = 8,
        useSpecLoad = true,
        nStoreQueue = 8,
        nMemQueue = 4,
    
        nGprPhy = 64,
        nGprReadPhy = 4,
        nGprWritePhy = 2,
    
        // ------------------------------
        //              CORE
        // ------------------------------
        nIOAddrBase = nIOCoreAddrBase,
        nMTimerOffset = "h00000000",
        nCTimerOffset = Array(
          "h00000200",
          "h00000240"
        ),
        nCTimerIrqId = Array(
          16, 17
        ),
        nHpmOffset = "h00010000",
        isHpmAct = Array("ALL"),
        hasHpmMap = Array(),
        nPltfIrqId = Array(),
        
        useScratch = true,
        nScratchAddrBase = nScratchAddrBase,
        nScratchByte = nScratchByte,
    
        nUnCacheBase = nUnCacheAddrBase,
        nUnCacheByte = nUnCacheByte,
    
        // ------------------------------
        //           L1I CACHE
        // ------------------------------
        useL1I = true,
        nL1INextDataByte = 8,
        nL1INextLatency = 1,
    
        useL1IPftch = false,
        nL1IPftchEntry = 4,
        nL1IPftchEntryAcc = 1,
        nL1IPftchMemRead = 1,
        nL1IPftchMemWrite = 1,
    
        nL1IMem = 1,
        nL1IMemReadPort = 2,
        nL1IMemWritePort = 1,
    
        slctL1IPolicy = "BitPLRU",
        nL1ISet = 4,
        nL1ILine = 4,
        nL1IData = 4,
    
        // ------------------------------
        //           L1D CACHE
        // ------------------------------
        useL1D = true,
        nL1DNextDataByte = 8,
        nL1DNextLatency = 1,
    
        useL1DPftch = false,
        nL1DPftchEntry = 4,
        nL1DPftchEntryAcc = 1,
        nL1DPftchMemRead = 1,
        nL1DPftchMemWrite = 1,
    
        nL1DMem = 1,
        nL1DMemReadPort = 2,
        nL1DMemWritePort = 1,
    
        slctL1DPolicy = "BitPLRU",
        nL1DSet = 4,
        nL1DLine = 4,
        nL1DData = 4,
    
        // ------------------------------
        //           L2 CACHE
        // ------------------------------
        useL2 = true,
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
      ))
    )    
  )

  // ******************************
  //              DMA
  // ******************************
  def useDma: Boolean
  def nDmaAddrBase: String
  def nDmaByte: Int
  def nDmaMilkDepth: Int
  def nDmaBufferDepth: Int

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
}
