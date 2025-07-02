/*
 * File: config.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-07-02 04:29:23 pm                                       *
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


object CheptelConfigBase extends CheptelConfig (
  // ******************************
  //             CORE
  // ******************************
  pBetizu = Array[BetizuParams](),
  pAubrac = Array(new AubracConfig(
    // ------------------------------
    //            GLOBAL
    // ------------------------------
    isSim = true,
    pcBoot = "h04000000",
    nVendorId = "h00000000",
    nImpId = "h00000000",
    nHartId = Array("h00000000"),

    // ------------------------------
    //              ISA
    // ------------------------------
    useExt = Array("M", "Zifencei"),
    nAddrBit = 32,
    nDataBit = 32, 
    usePriv = Array("M"),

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
    nBtbSet = 16,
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
    nIOAddrBase = "h10000000",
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
    pPmaInit = Array[PmaInitParams](
      new PmaInitConfig(
        nBase = "h18000000",
        nByte = "h08000000",
        isFixed = true,
        useCache = false
      )
    ),
    nPmaLowBit = 16,
    nHpmOffset = "h00010000",
    isHpmAct = Array("ALL"),
    hasHpmMap = Array(),
    nMemRegOffset = "h00018000",
    nMemReg = 8,
    nIhcOffset = "h00020000",
    hasIhcIn = Array(Array()), 
    hasIhcOut = Array(Array()),
    nIrqBusBit = 32,
    nIrqBusMap = Array(),
  
    useCRom = true,
    nCRomAddrBase = "h14000000",
    nCRomByte = "h00000040",
    isCRomType = Array("I", "D"),
    useCRam = true,
    nCRamAddrBase = "h16000000",
    nCRamByte = "h00000040",
    isCRamType = Array("D"),

    useIPort = true,
    useDPort = true,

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