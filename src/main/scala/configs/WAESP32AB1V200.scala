/*
 * File: WAESP32AB1V200.scala                                                  *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-08-21 09:33:58 am                                       *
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
        usePcBranchReg = false,
        useIf1Stage = false,
        useIf2Stage = true,
        nFetchBufferDepth = 8,  
        usePreJal = true,
        usePreBr = true,
    
        // ------------------------------
        //       NEXT-LINE PREDICTOR
        // ------------------------------
        useNlp = true,
        nBtbLine = 32,
        useBht = true,
        nBhtSet = 8,
        nBhtSetEntry = 128,
        nBhtBit = 2,
        useRsb = true,
        useRsbSpec = true,
        useRsbSpecReg = true,
        nRsbDepth = 32,
        useNlpInfoReg = false,
        useNlpBack = false,
    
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
        useIOReqReg = true,
        nMTimerOffset = "h00000000",
        nCTimerOffset = Array(
          "h00000200",
          "h00000240"
        ),
        nCTimerIrqMap = Array(
          16, 17
        ),
        nHpmOffset = "h00010000",
        isHpmAct = Array("ALL"),
        hasHpmMap = Array(),
        nIrqBusBit = 32,
        nIrqBusMap = Array(),
        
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

  // ******************************
  //            DISPLAY
  // ******************************
  def useDisplay: Boolean
  def nDisplayAddrBase: String
  def nDisplayDataByte: Int
  def nDisplayMilkDepth: Int
  def hasDisplayVgaRes: Array[String]
  def nDisplayVgaDepth: Int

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

  // ------------------------------
  //              MIG
  // ------------------------------
  def useMig: Boolean
  def nMigAddrBase: String
  def nMigByte: String
  def nMigDataByte: Int
  def nMigReqFifoDepth: Int
  def nMigAckFifoDepth: Int
  def nMigReadFifoDepth: Int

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
