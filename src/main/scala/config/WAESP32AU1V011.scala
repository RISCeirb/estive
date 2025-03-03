/*
 * File: WAESP32AU1V011.scala                                                  *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-03-03 09:46:22 am                                       *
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


trait WAESP32AU1V011 extends EstiveParams {
  // ******************************
  //            COMMON
  // ****************************** 
  // ------------------------------
  //            GLOBAL
  // ------------------------------
  def isSim: Boolean 
  def hasSimMem: Boolean  

  def pcBoot: String

  // ------------------------------
  //          CORE MAPPING
  // ------------------------------
  def nIOCoreAddrBase: String
  def nScratchMemAddrBase: String
  def nScratchMemByte: String
  def useCRom: Boolean
  def nCRomAddrBase: String
  def nCRomByte: String
  def isCRomType: Array[String]
  def useCRam: Boolean
  def nCRamAddrBase: String
  def nCRamByte: String
  def isCRamType: Array[String]
  def pPmaInit: Array[PmaInitParams]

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
        nFetchBit = 64,
        usePcBranchReg = false,
        useIf1Stage = false,
        useIf2Stage = false,
        nFetchBufferDepth = 12,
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
        nRsbDepth = 32,
        useNlpInfoReg = false,
        useNlpBack = false,
    
        // ------------------------------
        //           BACK END
        // ------------------------------
        usePriv = Array("M"),
        useExt = Array("M", "B", "C", "Zifencei", "Zicond"),
        nExStage = 1,
        useMemStage = true,
        useMulMode = "MUL1H1L1",
        nMulAddLevel = 3,
        nClMulXorLevel = 3,
        useMulDivReg = true,
        useBruBranchReg = true,
        useDMemReqBack = false,
        useDMemReqReg = false,
        useDMemReadReg = false,
        useDMemWriteReg = false,
        useGprBypass = true,
    
        // ------------------------------
        //              I/Os
        // ------------------------------
        nIOAddrBase = nIOCoreAddrBase,
        useIOReqReg = false,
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
        nIhcOffset = "h00020000",
        hasIhcIn = Array(Array()), 
        hasIhcOut = Array(Array()),
        nIrqBusBit = 32,
        nIrqBusMap = Array(),
        
        useScratchMem = false,
        nScratchMemAddrBase = nScratchMemAddrBase,
        nScratchMemByte = nScratchMemByte,
        useCRom = useCRom,
        nCRomAddrBase = nCRomAddrBase,
        nCRomByte = nCRomByte,
        isCRomType = isCRomType,
        useCRam = useCRam,
        nCRamAddrBase = nCRamAddrBase,
        nCRamByte = nCRamByte,
        isCRamType = isCRamType,
    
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

class WAESP32AU1V011CmodA735T extends WAESP32AU1V011
                                with BoardCmodA735T

object WAESP32AU1V011CmodA735T extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Estive(new WAESP32AU1V011CmodA735T()),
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

class WAESP32AU1V011ArtyA735T extends WAESP32AU1V011
                                with BoardArtyA735T

object WAESP32AU1V011ArtyA735T extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Estive(new WAESP32AU1V011ArtyA735T()),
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

