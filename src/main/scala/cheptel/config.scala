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
  pCore = Array(new AubracConfig(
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
    //             CACHE
    // ------------------------------
    aL1I = null,
    aL1D = null,
    aL2 = null,

    // ------------------------------
    //              CORE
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
    useDPort = true
  ))
)