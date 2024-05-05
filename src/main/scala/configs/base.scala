/*
 * File: base.scala                                                            *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-05-04 08:14:13 am                                       *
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


class EstiveConfigBase extends EstiveParams {
  // ******************************
  //            COMMON
  // ****************************** 
  // ------------------------------
  //            GLOBAL
  // ------------------------------
  def isSim: Boolean = false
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
        //            GENERIC
        // ------------------------------
        useHw = false,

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
        usePriv = Array("M"),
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
        useScratch = true,
        nScratchAddrBase = nScratchAddrBase,
        nScratchByte = nScratchByte,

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
  def useDma: Boolean = true
  def nDmaAddrBase: String = "h1f000000"
  def nDmaByte: Int = 8
  def nDmaMilkDepth: Int = 4
  def nDmaBufferDepth: Int = 8

  // ******************************
  //              I/Os
  // ******************************
  def nIOPltfAddrBase: String = "h18000000"
  def nPlicPrio: Int = 8
  def nGpio: Int = 64
  def nUart: Int = 1
  def nUartDefCycle: Int = 50
  def nUartDepth: Int = 16
  def nPTimer: Int = 2
  def usePs2Keyboard: Boolean = true
  def nSpi: Int = 1
  def nSpiSlave: Array[Int] = Array(1)
  def nSpiFifoDepth: Int = 8
  def nI2c: Int = 1
  def nI2cFifoDepth: Int = 8
  def nPwm: Int = 6
  def nScan7s: Int = 1
  def nEthMac: Int = 1
  def hasEthMacFormat: Array[String] = Array("MII")
  def nEthMacTxFlowDepth: Int = 32
  def nEthMacTxBuffer : Int = 2
  def nEthMacTxBufferDepth: Int = 256
  def nEthMacRxFlowDepth: Int = 32
  def nEthMacRxBuffer : Int = 2
  def nEthMacRxBufferDepth: Int = 256
  def nD32: Int = 0
  def nD32Depth: Int = 4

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
