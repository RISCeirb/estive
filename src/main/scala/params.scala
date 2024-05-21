/*
 * File: params.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-05-21 10:37:08 pm                                       *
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

import herd.common.core._
import herd.common.gen._
import herd.common.mem.milk._
import herd.common.mem.axi4._
import herd.common.mem.asram._
import herd.common.mem.ram._
import herd.core.aubrac._
import herd.core.salers._
import herd.core.abondance._
import herd.io.pltf._
import herd.io.dma._


trait EstiveParams extends GenParams {    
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
  def pCheptel: Array[CheptelParams]
  def nCheptel: Int = pCheptel.size
  def pCore: Array[CoreParams] = {
    var a: Array[CoreParams] = Array()
    for (ce <- 0 until nCheptel) {
      a = Array.concat(a, pCheptel(ce).pCore)
    }
    return a
  }
  def nCore: Int = pCore.size
  def pHart: Array[CoreParams] = {
    var a: Array[CoreParams] = Array()
    for (ce <- 0 until nCheptel) {
      a = Array.concat(a, pCheptel(ce).pHart)
    }
    return a
  }  
  def nHart: Int = pHart.size
  
  def pMPort: Array[MilkParams] = {
    var php: Array[MilkParams] = Array()
    for (ce <- 0 until nCheptel) {
      php = Array.concat(php, pCheptel(ce).pMPort)
    }
    return php
  }
  def nMPort: Int = pMPort.size

  // ******************************
  //            GLOBAL
  // ******************************
  def nAddrBit: Int = {
    var bit: Int = 0
    for (ce <- 0 until nCheptel) {
      if (pCheptel(ce).nAddrBit > bit) {
        bit = pCheptel(ce).nAddrBit
      }
    }
    return bit
  }
  def nInstrBit: Int = {
    var bit: Int = 0
    for (ce <- 0 until nCheptel) {
      if (pCheptel(ce).nInstrBit > bit) {
        bit = pCheptel(ce).nInstrBit
      }
    }
    return bit
  }
  def nDataBit: Int = {
    var bit: Int = 0
    for (ce <- 0 until nCheptel) {
      if (pCheptel(ce).nDataBit > bit) {
        bit = pCheptel(ce).nDataBit
      }
    }
    return bit
  }
  def nCommit: Int = {
    var co: Int = 0
    for (ce <- 0 until nCheptel) {
      co = co + pCheptel(ce).nCommit
    }
    return co
  }

  // ******************************
  //            GENERIC
  // ******************************
  def useHw: Boolean = {
    var use: Boolean = false
    for (ce <- 0 until nCheptel) {
      if (pCheptel(ce).useHw) {
        use = true
      }
    }
    return use 
  }

  // ******************************
  //              DMA
  // ******************************
  def useDma: Boolean
  def nDmaAddrBase: String
  def nDmaByte: Int
  def nDmaMilkDepth: Int
  def nDmaBufferDepth: Int

  def pDmaPort: MilkParams = new MilkConfig(
    isSim = isSim,

    readOnly = false,
    nHart = nHart,
    nAddrBit = nAddrBit,
    useAmo = false,
    nDataByte = nDmaByte,

    useHw = useHw
  )

  def pDma: DmaParams = new DmaConfig (
    pMilk = pDmaPort,
    pPort = Array(pBus),

    nAddrBase = nDmaAddrBase,

    useHw = useHw,

    useReqReg = true,
    nSpi = nSpi,
    nMilkDepth = nDmaMilkDepth,
    nBufferDepth = nDmaBufferDepth
  ) 

  // ******************************
  //              BUS
  // ******************************
  def pBPort: Array[MilkParams] = {
    var pb = Array[MilkParams]()

    if (useDma) {
      pb = pb :+ pDmaPort
      pb = pb :+ pDmaPort
    }
    pb = Array.concat(pb, pMPort)

    return pb
  }
  def nBPort: Int = pBPort.size
  def pBus: MilkParams = MILK.node(pBPort)

  // ******************************
  //              I/Os
  // ******************************
  def pIOPltf: Array[IOPltfParams]
  def nIOPltf: Int = pIOPltf.size

//  def nIOPltfAddrBase: String
//  def nPAdvTimerOffset: Array[String]
//  def nPAdvTimer: Int = nPAdvTimerOffset.size
//  def nPTimerOffset: Array[String]
//  def nPTimer: Int = nPTimerOffset.size
//  def nGpio32Offset: Array[String]
//  def nGpio32: Int = nGpio32Offset.size
//  def nSpiOffset: Array[String]
//  def nSpi: Int = nSpiOffset.size
//  def nSpiSlave: Array[Int]
//  def nSpiFifoDepth: Int
//  def nUartOffset: Array[String]
//  def nUart: Int = nUartOffset.size
//  def nUartFifoDepth: Int
//  def nI2cOffset: Array[String]
//  def nI2c: Int = nI2cOffset.size
//  def nI2cFifoDepth: Int
//  def nScan7sOffset: Array[String]
//  def nScan7s: Int = nScan7sOffset.size
//  def nPs2KeyboardOffset: Array[String]
//  def nPs2Keyboard: Int = nPs2KeyboardOffset.size
//  def nPs2KeyboardFifoDepth: Int
//  def nEthMacOffset: Array[String]
//  def nEthMac: Int = nEthMacOffset.size
//  def hasEthMacFormat: Array[String]
//  def nEthMacTxFlowDepth: Int
//  def nEthMacTxBuffer : Int
//  def nEthMacTxBufferDepth: Int
//  def nEthMacRxFlowDepth: Int
//  def nEthMacRxBuffer : Int
//  def nEthMacRxBufferDepth: Int
//  def nD32Offset: Array[String]
//  def nD32: Int = nD32Offset.size
//  def nD32FifoDepth: Int
//
//  def pIO: IOPltfParams = new IOPltfConfig (
//    pPort                 = Array(pBus)           ,
//
//    isSim                 = isSim                 ,
//
//    nAddrBit              = nAddrBit              ,
//    nAddrBase             = nIOPltfAddrBase       ,
//
//    useHw                 = useHw                 ,
//
//    useReqReg             = true                  ,
//    nPAdvTimerOffset      = nPAdvTimerOffset      ,
//    nPTimerOffset         = nPTimerOffset         ,
//    nGpio32Offset         = nGpio32Offset         ,
//    nSpiOffset            = nSpiOffset            ,
//    nSpiSlave             = nSpiSlave             ,
//    nSpiFifoDepth         = nSpiFifoDepth         ,
//    nUartOffset           = nUartOffset           ,
//    nUartFifoDepth        = nUartFifoDepth        ,
//    nI2cOffset            = nI2cOffset            ,
//    nI2cFifoDepth         = nI2cFifoDepth         ,
//    nScan7sOffset         = nScan7sOffset         ,
//    nPs2KeyboardOffset    = nPs2KeyboardOffset    ,
//    nPs2KeyboardFifoDepth = nPs2KeyboardFifoDepth ,
//    nEthMacOffset         = nEthMacOffset         ,
//    hasEthMacFormat       = hasEthMacFormat       ,     
//    nEthMacTxFlowDepth    = nEthMacTxFlowDepth    ,    
//    nEthMacTxBuffer       = nEthMacTxBuffer       ,    
//    nEthMacTxBufferDepth  = nEthMacTxBufferDepth  ,    
//    nEthMacRxFlowDepth    = nEthMacRxFlowDepth    ,    
//    nEthMacRxBuffer       = nEthMacRxBuffer       ,    
//    nEthMacRxBufferDepth  = nEthMacRxBufferDepth  ,    
//    nD32Offset            = nD32Offset            ,    
//    nD32FifoDepth         = nD32FifoDepth             
//  )

  def nPAdvTimer: Int = {
    var at: Int = 0

    for (pio <- pIOPltf) {
      at = at + pio.nPAdvTimer
    }

    return at
  }

  def nPTimer: Int = {
    var t: Int = 0

    for (pio <- pIOPltf) {
      t = t + pio.nPTimer
    }

    return t
  }
  
  def nGpio32: Int = {
    var g32: Int = 0

    for (pio <- pIOPltf) {
      g32 = g32 + pio.nGpio32
    }

    return g32
  }
  
  def nSpi: Int = {
    var s: Int = 0

    for (pio <- pIOPltf) {
      s = s + pio.nSpi
    }

    return s
  }
  
  def nSpiSlave: Array[Int] = {
    var slave: Array[Int] = Array()

    for (pio <- pIOPltf) {
      for (s <- 0 until pio.nSpi) {
        slave = slave :+ pio.nSpiSlave(s)
      }
    }

    return slave
  }
  
  def nUart: Int = {
    var u: Int = 0

    for (pio <- pIOPltf) {
      u = u + pio.nUart
    }

    return u
  }
  
  def nI2c: Int = {
    var i: Int = 0

    for (pio <- pIOPltf) {
      i = i + pio.nI2c
    }

    return i
  }
  
  def nScan7s: Int = {
    var s7: Int = 0

    for (pio <- pIOPltf) {
      s7 = s7 + pio.nScan7s
    }

    return s7
  }
  
  def nPs2Keyboard: Int = {
    var pk: Int = 0

    for (pio <- pIOPltf) {
      pk = pk + pio.nPs2Keyboard
    }

    return pk
  }
  
  def nEthMac: Int = {
    var em: Int = 0

    for (pio <- pIOPltf) {
      em = em + pio.nEthMac
    }

    return em
  }
  
  def nD32: Int = {
    var d32: Int = 0

    for (pio <- pIOPltf) {
      d32 = d32 + pio.nD32
    }

    return d32
  }

  // ******************************
  //           INTERFACE
  // ******************************
  // ------------------------------
  //             ASRAM
  // ------------------------------
  def useASram: Boolean
  def nASramAddrBase: String
  def nASramByte: String

  def pMilkASram: MilkASramParams = new MilkASramConfig (
    pPort = Array(pBus),

    nAddrBase = nASramAddrBase,
    nByte = nASramByte,

    useHw = useHw,

    nASramDataBit = 8,
    nASramReqDepth = 2,
    nASramOpDepth = 2,
    nASramReadDepth = 2  
  )

  def pASram: ASramParams = pMilkASram.pASram

  // ------------------------------
  //             AXI4
  // ------------------------------
  def useAxi4: Boolean
  def nAxi4AddrBase: String
  def nAxi4Byte: String

  def pMilkAxi4: MilkAxi4Params = new MilkAxi4Config (
    pPort     = Array(pBus)   ,

    nAddrBase = nAxi4AddrBase ,
    nByte = nAxi4Byte         ,

    useHw = useHw             ,

    nDepth = 4
  )

  def pAxi4: Axi4Params = pMilkAxi4.pAxi4

  // ******************************
  //            MEMORY
  // ******************************
  // ------------------------------
  //             BOOT
  // ------------------------------
  def nBootAddrBase: String
  def nBootByte: String

  def pBoot: MilkRamParams = new MilkRamConfig (
    pPort     = Array(pBus, pBus)       ,

    isSim     = isSim                   ,
    hasSimRam = hasSimMem               ,

    useHw     = useHw                   ,
    initFile  = "boot.mem"              ,
    isRom     = true                    ,
    nAddrBase = nBootAddrBase           ,
    useReqReg = false                   ,
    nByte     = nBootByte
  ) 

  // ------------------------------
  //             iROM
  // ------------------------------
  def useiRom: Boolean
  def niRomAddrBase: String
  def niRomByte: String

  def piRom: MilkRamParams = new MilkRamConfig (
    pPort     = Array(pBus, pBus)       ,

    isSim     = isSim                   ,
    hasSimRam = hasSimMem               ,

    useHw     = useHw                   ,
    initFile  = "irom.mem"              ,
    isRom     = true                    ,
    nAddrBase = niRomAddrBase           ,
    useReqReg = false                   ,
    nByte     = niRomByte
  )  

  // ------------------------------
  //             iRAM
  // ------------------------------
  def useiRam: Boolean
  def niRamAddrBase: String
  def niRamByte: String

  def piRam: MilkRamParams = new MilkRamConfig (
    pPort     = Array(pBus, pBus)       ,

    isSim     = isSim                   ,
    hasSimRam = hasSimMem               ,

    useHw     = useHw                   ,
    initFile  = ""                      ,
    isRom     = false                   ,
    nAddrBase = niRamAddrBase           ,
    useReqReg = false                   ,  
    nByte     = niRamByte               
  )

  // ******************************
  //          INTERCONNECT
  // ******************************
  def pBusCross: MilkCrossbarParams = new MilkCrossbarConfig (
    pMaster = pBPort                    ,
    useMem = true                       ,
    pMem        = {
      var pmem = Array[MilkMemParams]()
      pmem = pmem :+ pBoot
      pmem = pmem :+ pBoot
      if (useiRom) {
        pmem = pmem :+ piRom
        pmem = pmem :+ piRom
      }
      if (useiRam) {
        pmem = pmem :+ piRam
        pmem = pmem :+ piRam
      }
      for (pio <- pIOPltf) {
        pmem = pmem :+ pio
      }      
      if (useDma) {
        pmem = pmem :+ pDma
      }
      if (useASram) {
        pmem = pmem :+ pMilkASram
      }
      if (useAxi4) {
        pmem = pmem :+ pMilkAxi4
      }
      pmem
    }                                   ,
    nDefault = 0                        ,
    nBus = 0                            ,
    
    isSim = isSim                       ,  

    useHw = useHw                       ,
    nDepth = 4                          ,
    useDirect = false
  )
}

case class EstiveConfig (  
  // ******************************
  //            COMMON
  // ****************************** 
  // ------------------------------
  //            GLOBAL
  // ------------------------------
  isSim: Boolean,  
  hasSimMem : Boolean,

  pcBoot: String,

  // ------------------------------
  //          CORE MAPPING
  // ------------------------------
  nIOCoreAddrBase: String,
  nScratchAddrBase: String,
  nScratchByte: String,
  nUnCacheAddrBase: String,
  nUnCacheByte: String,

  // ******************************
  //            CHEPTEL            
  // ******************************
  pCheptel: Array[CheptelParams],

  // ******************************
  //              DMA
  // ******************************
  useDma: Boolean,
  nDmaAddrBase: String,
  nDmaByte: Int,
  nDmaMilkDepth: Int,
  nDmaBufferDepth: Int,

  // ******************************
  //              I/Os
  // ******************************
  pIOPltf: Array[IOPltfParams],

//  nIOPltfAddrBase: String,
//  nPAdvTimerOffset: Array[String],
//  nPTimerOffset: Array[String],
//  nGpio32Offset: Array[String],
//  nSpiOffset: Array[String],
//  nSpiSlave: Array[Int],
//  nSpiFifoDepth: Int,
//  nUartOffset: Array[String],
//  nUartFifoDepth: Int,
//  nI2cOffset: Array[String],
//  nI2cFifoDepth: Int,
//  nScan7sOffset: Array[String],
//  nPs2KeyboardOffset: Array[String],
//  nPs2KeyboardFifoDepth: Int,
//  nEthMacOffset: Array[String],
//  hasEthMacFormat: Array[String],
//  nEthMacTxFlowDepth: Int,
//  nEthMacTxBuffer: Int,
//  nEthMacTxBufferDepth: Int,
//  nEthMacRxFlowDepth: Int,
//  nEthMacRxBuffer: Int,
//  nEthMacRxBufferDepth: Int,
//  nD32Offset: Array[String],
//  nD32FifoDepth: Int,

  // ******************************
  //           INTERFACE
  // ******************************
  // ------------------------------
  //             ASRAM
  // ------------------------------
  useASram: Boolean,
  nASramAddrBase: String,
  nASramByte: String,

  // ------------------------------
  //             AXI4
  // ------------------------------
  useAxi4: Boolean,
  nAxi4AddrBase: String,
  nAxi4Byte: String,

  // ******************************
  //             MEMORY
  // ******************************
  // ------------------------------
  //             BOOT
  // ------------------------------
  nBootAddrBase: String,
  nBootByte: String,

  // ------------------------------
  //             iROM
  // ------------------------------
  useiRom: Boolean,
  niRomAddrBase: String,
  niRomByte: String,

  // ------------------------------
  //             iRAM
  // ------------------------------
  useiRam: Boolean,
  niRamAddrBase: String,
  niRamByte: String
) extends EstiveParams