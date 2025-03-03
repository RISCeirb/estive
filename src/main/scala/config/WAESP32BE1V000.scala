/*
 * File: WAESP32BE1V000.scala                                                  *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-03-03 09:46:36 am                                       *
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


trait WAESP32BE1V000 extends EstiveParams {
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
      pBetizu = Array[BetizuParams](new BetizuConfig(
        // ------------------------------
        //            GLOBAL
        // ------------------------------
        isSim = true,

        pcBoot = pcBoot,
        nVendorId = "h00000000",
        nImpId = "h00000000",
        nHartId = Array("h00000000"),

        // ------------------------------
        //            PIPELINE
        // ------------------------------
        useExt = Array(),
        useL0IBuffer = true,
        nL0IBufferDepth = 2,
        useIfStage = false,
        useIdStage = false,
        nExBufferDepth = 2,
        useGprBypass = true,

        // ------------------------------
        //              CORE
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
        isCRamType = isCRamType
      )),
      pAubrac = Array[AubracParams](),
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

class WAESP32BE1V000CW305A7100T extends WAESP32BE1V000
                                with BoardCW305A7100T

object WAESP32BE1V000CW305A7100T extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Estive(new WAESP32BE1V000CW305A7100T()),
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
