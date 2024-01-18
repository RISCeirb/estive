/*
 * File: WAESP32AU1V010.scala                                                  *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-01-18 08:40:19 am                                       *
 * Modified By: Mathieu Escouteloup                                            *
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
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


trait WAESP32AU1V010 extends EstiveParams {
  // ******************************
  //            COMMON
  // ****************************** 
  // ------------------------------
  //            GLOBAL
  // ------------------------------
  def isSim: Boolean  

  def pcBoot: String

  // ------------------------------
  //          CORE MAPPING
  // ------------------------------
  def nIOCoreAddrBase: String
  def nUnCacheAddrBase: String
  def nUnCacheByte: String

  // ******************************
  //            CHEPTEL
  // ******************************
  def pCheptel: Array[CheptelParams] = Array(
    new CheptelConfig(
      pAubrac = Array[AubracParams](new AubracConfig(
        // ------------------------------
        //            GLOBAL
        // ------------------------------
        isSim = isSim,

        pcBoot = pcBoot,
        nAddrBit = 32,
        nDataBit = 32, 

        // ------------------------------
        //            CHAMP
        // ------------------------------
        useChamp = false,
        nChampReg = 4,
        useChampExt = Array(""),
        nChampTrapLvl = 2,

        nPart = 2,
        nFieldFlushCycle = 10,

        // ------------------------------
        //            GENERIC
        // ------------------------------
        useHw = true,

        // ------------------------------
        //           FRONT END
        // ------------------------------
        nFetchBit = 32,
        useIf1Stage = false,
        useIf2Stage = false,
        nFetchBufferDepth = 2,
        usePreJal = false,
        usePreBr = false,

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
        useExt = Array("M", "Zifencei"),
        nExStage = 1,
        useMemStage = true,
        useMulDivReg = true,
        useBranchReg = true,
        useGprBypass = true,

        // ------------------------------
        //              I/Os
        // ------------------------------
        nIOAddrBase = nIOCoreAddrBase,
        nScratch = 8,
        nCTimer = 2,
        isHpmAct = Array("ALL"),
        hasHpmMap = Array(),

        nUnCacheBase = nUnCacheAddrBase,
        nUnCacheByte = nUnCacheByte,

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
      pSalers = Array[SalersParams](),
      pAbondance = Array[AbondanceParams]()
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
  def nIOAddrBase: String
  def nPlicPrio: Int
  def nGpio: Int
  def nUart: Int
  def nUartDefCycle: Int
  def nUartDepth: Int
  def nPTimer: Int
  def usePs2Keyboard: Boolean
  def nSpi: Int
  def nSpiSlave: Array[Int]
  def nSpiFifoDepth: Int
  def nI2c: Int 
  def nI2cFifoDepth: Int
  def nEthMac: Int
  def nEthMacRxDepth: Int
  def nEthMacTxDepth: Int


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

class WAESP32AU1V010Sim extends WAESP32AU1V010
                                with BoardSim

object WAESP32AU1V010Sim extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Estive(new WAESP32AU1V010Sim()),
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

class WAESP32AU1V010CmodA735T extends WAESP32AU1V010
                                with BoardCmodA735T

object WAESP32AU1V010CmodA735T extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Estive(new WAESP32AU1V010CmodA735T()),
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

class WAESP32AU1V010ArtyA735T extends WAESP32AU1V010
                                with BoardArtyA735T

object WAESP32AU1V010ArtyA735T extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Estive(new WAESP32AU1V010ArtyA735T()),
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

class WAESP32AU1V010NexysA7100T extends WAESP32AU1V010
                                with BoardNexysA7100T

object WAESP32AU1V010NexysA7100T extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Estive(new WAESP32AU1V010NexysA7100T()),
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

