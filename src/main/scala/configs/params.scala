/*
 * File: params.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-01-17 10:17:33 pm                                       *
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
  //            CHAMP
  // ******************************
  def useChamp: Boolean = {
    var use: Boolean = false
    for (ce <- 0 until nCheptel) {
      if (pCheptel(ce).useChamp) {
        use = true
      }
    }
    return use 
  }
  def nChampTrapLvl: Int = {
    var lvl: Int = 0
    for (ce <- 0 until nCheptel) {
      if (pCheptel(ce).nChampTrapLvl > lvl) {
        lvl = pCheptel(ce).nChampTrapLvl
      }
    }
    return lvl    
  }
  def useField: Boolean = useChamp
  def nField: Int = {
    var f: Int = 0
    for (ce <- 0 until nCheptel) {
      f = f + pCheptel(ce).nField
    }
    return f
  }
  def multiField: Boolean = true
  def nPart: Int = {
    var pa: Int = 0
    for (ce <- 0 until nCheptel) {
      pa = pa + pCheptel(ce).nPart
    }
    return pa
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

    useField = useField,
    nField = nField,
    multiField = multiField,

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
  def pBus: MilkParams = MILK.node(pBPort, true)

  // ******************************
  //              I/Os
  // ******************************
  def nIOPltfAddrBase: String
  def nIOAddrBase: String = nIOPltfAddrBase
  def nPlicPrio: Int
  def nGpio: Int
  def nGpio32b: Int = (nGpio + 32 - 1) / 32 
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
  def nPwm: Int
  def nD32: Int
  def nD32Depth: Int

  def pIO: IOPltfParams = new IOPltfConfig (
    pPort               = Array(pBus)         ,

    isSim               = isSim               ,

    nAddrBit            = nAddrBit            ,
    nAddrBase           = nIOAddrBase         ,

    nChampTrapLvl       = nChampTrapLvl       ,

    useHw               = useHw               ,

    useReqReg           = true                ,
    nPlicPrio           = nPlicPrio           ,
    nGpio               = nGpio               ,
    useDma              = useDma              ,
    nUart               = nUart               ,
    nUartFifoDepth      = nUartDepth          ,
    nPTimer             = nPTimer             ,
    usePs2Keyboard      = usePs2Keyboard      ,
    nSpi                = nSpi                ,
    nSpiSlave           = nSpiSlave           ,
    nSpiFifoDepth       = nSpiFifoDepth       ,
    nI2c                = nI2c                ,
    nI2cFifoDepth       = nI2cFifoDepth       ,
    nEthMac             = nEthMac             ,
    nEthMacRxDepth      = nEthMacRxDepth      ,
    nEthMacTxDepth      = nEthMacTxDepth      ,
    nPwm                = nPwm                ,
    nD32                = nD32                ,
    nD32Depth           = nD32Depth
  )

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
      pmem = pmem :+ pIO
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

    multiField = true                   ,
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

  pcBoot: String,

  // ------------------------------
  //          CORE MAPPING
  // ------------------------------
  nIOCoreAddrBase: String,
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
  nIOPltfAddrBase: String,
  nPlicPrio: Int,
  nGpio: Int,
  nUart: Int,
  nUartDefCycle: Int,
  nUartDepth: Int,
  nPTimer: Int,
  usePs2Keyboard: Boolean,
  nSpi: Int,
  nSpiSlave: Array[Int],
  nSpiFifoDepth: Int,
  nI2c: Int,
  nI2cFifoDepth: Int,
  nEthMac: Int,
  nEthMacRxDepth: Int,
  nEthMacTxDepth: Int,
  nPwm: Int,
  nD32: Int,
  nD32Depth: Int,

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