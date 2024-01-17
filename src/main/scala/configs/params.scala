/*
 * File: params.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-01-17 10:49:42 am                                       *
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
  //             CORE
  // ******************************
  def nIOCoreAddrBase: String
  def nUnCacheAddrBase: String
  def nUnCacheByte: String

  def pAubrac: Array[AubracParams]
  def pSalers: Array[SalersParams]
  def pAbondance: Array[AbondanceParams]
  def pCore: Array[CoreParams] = {
    var a: Array[CoreParams] = Array()
    for (pa <- pAbondance) {
      a = a :+ pa
    }
    for (ps <- pSalers) {
      a = a :+ ps
    }
    for (pa <- pAubrac) {
      a = a :+ pa
    }
    return a
  }
  def pHart: Array[CoreParams] = {
    var a: Array[CoreParams] = Array()
    for (pc <- pCore) {
      for (h <- 0 until pc.nHart) {
        a = a :+ pc
      }      
    }
    return a
  }
  
  def nAubrac: Int = pAubrac.size
  def nSalers: Int = pSalers.size
  def nAbondance: Int = pAbondance.size
  def nCore: Int = pCore.size
  def nHart: Int = pHart.size

  // ******************************
  //            GLOBAL
  // ******************************
  def debug: Boolean
  def nAddrBit: Int = {
    if (nAbondance > 0) {
      return pAbondance(0).nAddrBit
    } else if (nSalers > 0) {
      return pSalers(0).nAddrBit
    } else {
      return pAubrac(0).nAddrBit
    }  
  }
  def nInstrBit: Int = 32
  def nDataBit: Int = {
    if (nAbondance > 0) {
      return pAbondance(0).nDataBit
    } else if (nSalers > 0) {
      return pSalers(0).nDataBit
    } else {
      return pAubrac(0).nDataBit
    }   
  }
  def nCommit: Int = {
    var c: Int = 0

    for (a <- 0 until nAubrac) {
      c = c + pAubrac(a).nCommit
    }

    for (s <- 0 until nSalers) {
      c = c + pSalers(s).nCommit
    }

    for (a <- 0 until nAbondance) {
      c = c + pAbondance(a).nCommit
    }

    c
  }

  // ******************************
  //            CHAMP
  // ******************************
  def useChamp: Boolean = {
    if (nAbondance > 0) {
      return pAbondance(0).useChamp
    } else if (nSalers > 0) {
      return pSalers(0).useChamp
    } else {
      return pAubrac(0).useChamp
    }    
  }
  def nChampTrapLvl: Int = {
    if (nAbondance > 0) {
      return pAbondance(0).nChampTrapLvl
    } else if (nSalers > 0) {
      return pSalers(0).nChampTrapLvl
    } else {
      return pAubrac(0).nChampTrapLvl
    }      
  }
  def useField: Boolean = {
    if (nAbondance > 0) {
      return pAbondance(0).useField
    } else if (nSalers > 0) {
      return pSalers(0).useField
    } else {
      return pAubrac(0).useField
    }  
  }
  def nField: Int = {
    if (nAbondance > 0) {
      return pAbondance(0).nField
    } else if (nSalers > 0) {
      return pSalers(0).nField
    } else {
      return pAubrac(0).nField
    }  
  }
  def multiField: Boolean = true
  def nPart: Int = {
    if (nAbondance > 0) {
      return pAbondance(0).nPart
    } else if (nSalers > 0) {
      return pSalers(0).nPart
    } else {
      return pAubrac(0).nPart
    }
  }

  // ******************************
  //            GENERIC
  // ******************************
  def useHw: Boolean = {
    if (nAbondance > 0) {
      return pAbondance(0).useHw
    } else if (nSalers > 0) {
      return pSalers(0).useHw
    } else {
      return pAubrac(0).useHw
    }    
  }

  // ******************************
  //              DMA
  // ******************************
  def useDma: Boolean
  def nDmaAddrBase: String
  def nDmaByte: Int
  def nDmaMilkDepth: Int
  def nDmaBufferDepth: Int

  def pDmaMilk: MilkParams = new MilkConfig(
    debug = debug,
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
    pMilk = pDmaMilk,
    pPort = Array(pLLBus),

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
  def pLLArray: Array[MilkParams] = {
    var pbus = Array[MilkParams]()

    if (useDma) {
      pbus = pbus :+ pDmaMilk
      pbus = pbus :+ pDmaMilk
    }

    for (a <- 0 until nAbondance) {
      if (pAbondance(a).nIPort > 0) pbus = Array.concat(pbus, pAbondance(a).pIPort)
      if (pAbondance(a).nDPort > 0) pbus = Array.concat(pbus, pAbondance(a).pDPort)
      if (pAbondance(a).nMPort > 0) pbus = Array.concat(pbus, pAbondance(a).pMPort)  
    }

    for (s <- 0 until nSalers) {
      if (pSalers(s).nIPort > 0) pbus = Array.concat(pbus, pSalers(s).pIPort)
      if (pSalers(s).nDPort > 0) pbus = Array.concat(pbus, pSalers(s).pDPort)
      if (pSalers(s).nMPort > 0) pbus = Array.concat(pbus, pSalers(s).pMPort)  
    }

    for (a <- 0 until nAubrac) {
      if (pAubrac(a).nIPort > 0) pbus = Array.concat(pbus, pAubrac(a).pIPort)
      if (pAubrac(a).nDPort > 0) pbus = Array.concat(pbus, pAubrac(a).pDPort)
      if (pAubrac(a).nMPort > 0) pbus = Array.concat(pbus, pAubrac(a).pMPort)  
    }

    return pbus
  }
  def pLLBus: MilkParams = MILK.node(pLLArray, true)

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
    pPort               = Array(pLLBus)       ,

    debug               = debug               ,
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
    pPort = Array(pLLBus),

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
    pPort     = Array(pLLBus) ,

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
    pPort     = Array(pLLBus, pLLBus)   ,
    debug     = debug                   ,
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
    pPort     = Array(pLLBus, pLLBus)   ,
    debug     = debug                   ,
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
    pPort     = Array(pLLBus, pLLBus)   ,
    debug     = debug                   ,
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
  def pLLCross: MilkCrossbarParams = new MilkCrossbarConfig (
    pMaster = pLLArray                  ,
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
    
    debug = debug                       ,  
    multiField = true                   ,
    useHw = useHw                       ,
    nDepth = 4                          ,
    useDirect = false
  )
}

case class EstiveConfig (  
  // ******************************
  //            GLOBAL
  // ******************************
  debug: Boolean,

  // ******************************
  //             CORE
  // ******************************
  // ------------------------------
  //            MAPPING
  // ------------------------------
  nIOCoreAddrBase: String,
  nUnCacheAddrBase: String,
  nUnCacheByte: String,

  // ------------------------------
  //           INSTANCE
  // ------------------------------
  pAubrac: Array[AubracParams],
  pSalers: Array[SalersParams],
  pAbondance: Array[AbondanceParams],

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

//trait CoreParams {    
//  // ******************************
//  //            GLOBAL
//  // ******************************
//  def debug: Boolean  
//  def pcBoot: String
//
//  // ******************************
//  //          CORE MAPPING
//  // ******************************
//  def nIOCoreAddrBase: String
//  def nUnCacheAddrBase: String
//  def nUnCacheByte: String
//  
//  // ******************************
//  //             CORE
//  // ******************************
//  def pAubrac: Array[AubracParams]
//  def pSalers: Array[SalersParams]
//  def pAbondance: Array[AbondanceParams]
//}