/*
 * File: params.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-04-26 04:13:21 pm                                       *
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
import Array._

import herd.common.core._
import herd.common.gen._
import herd.common.mem.milk._
import herd.common.mem.axi4._
import herd.common.mem.asram._
import herd.common.mem.mig._
import herd.common.mem.ram._
import herd.io.core.pma.{PmaInitParams,PmaInitConfig}
import herd.io.pltf._
import herd.io.dma._
import herd.io.display._


trait EstiveParams extends GenParams {    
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
  def pCheptel: Array[CheptelParams]
  def nCheptel: Int = pCheptel.size
  def pCore: Array[CoreParams] = {
    var pc: Array[CoreParams] = Array()
    for (ce <- 0 until nCheptel) {
      pc = Array.concat(pc, pCheptel(ce).pCore)
    }
    return pc
  }
  def nCore: Int = pCore.size
  def nHartId: Array[String] = {
    var a: Array[String] = Array()
    for (pc <- pCore) {
      a = Array.concat(a, pc.nHartId)     
    }
    return a
  }
  def pHart: Array[CoreParams] = {
    var ph: Array[CoreParams] = Array()
    for (ce <- 0 until nCheptel) {
      ph = Array.concat(ph, pCheptel(ce).pHart)
    }
    return ph
  }  
  def nHart: Int = pHart.size
  def nContext: Int = {
    var x: Int = 0
    for (ce <- 0 until nCheptel) {
      x = x + pCheptel(ce).nContext
    }
    return x
  }
  
  def pMPort: Array[MilkParams] = {
    var pmp: Array[MilkParams] = Array()
    for (ce <- 0 until nCheptel) {
      pmp = Array.concat(pmp, pCheptel(ce).pMPort)
    }
    return pmp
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

  def nIhcInHart: Array[Int] = {
    var a: Array[Int] = Array()
    for (ce <- pCheptel) {
      a = Array.concat(a, ce.nIhcInHart)
    }
    return a
  }
  def pIhcIn: Array[Array[IhcLinkParams]] = {
    var a: Array[Array[IhcLinkParams]] = Array()
    for (ce <- pCheptel) {
      a = Array.concat(a, ce.pIhcIn)
    }
    return a
  }
  def nIhcOutHart: Array[Int] = {
    var a: Array[Int] = Array()
    for (ce <- pCheptel) {
      a = Array.concat(a, ce.nIhcOutHart)
    }
    return a
  }
  def pIhcOut: Array[Array[IhcLinkParams]] = {
    var a: Array[Array[IhcLinkParams]] = Array()
    for (ce <- pCheptel) {
      a = Array.concat(a, ce.pIhcOut)
    }
    return a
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
    isSim = isSim,

    readOnly = false,
    nHart = nHart,
    nAddrBit = nAddrBit,
    useAmo = false,
    nDataByte = nDmaByte
  )

  def pDma: DmaParams = new DmaConfig (
    pMilk = pDmaMilk,
    pPort = Array(pBus),

    nAddrBase = nDmaAddrBase,

    useReqReg = true,
    nSpi = nSpi,
    nMilkDepth = nDmaMilkDepth,
    nBufferDepth = nDmaBufferDepth
  ) 

  // ******************************
  //            DISPLAY
  // ******************************
  def useDisplay: Boolean
  def nDisplayAddrBase: String
  def nDisplayDataByte: Int
  def nDisplayMilkDepth: Int
  def useVga: Boolean = useDisplay
  def hasDisplayVgaRes: Array[String]
  def nDisplayVgaDepth: Int

  def pDisplayMilk: MilkParams = new MilkConfig(
    isSim = isSim,

    readOnly = true,
    nHart = 1,
    nAddrBit = nAddrBit,
    useAmo = false,
    nDataByte = nDisplayDataByte
  )

  def pDisplay: DisplayParams = new DisplayConfig (
    pMilk = pDisplayMilk,
    pPort = Array(pBus),

    nAddrBase = nDisplayAddrBase,

    useReqReg = true,
    nVdmaMemFifoDepth = nDisplayMilkDepth,
    hasVgaRes = hasDisplayVgaRes,
    nVgaBufferDepth = nDisplayVgaDepth,
    nVgaBufferSync = 2
  ) 

  // ******************************
  //              BUS
  // ******************************
  def pBPort: Array[MilkParams] = {
    var pb = Array[MilkParams]()

    if (useDma) {
      pb = pb :+ pDmaMilk
      pb = pb :+ pDmaMilk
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

  def nIrqBusBit: Int = {
    var bit: Int = 0
    for (ce <- 0 until nCheptel) {
      if (pCheptel(ce).nIrqBusBit > bit) {
        bit = pCheptel(ce).nIrqBusBit
      }
    }
    return bit
  }

  def nPlic: Int = {
    var pl: Int = 0

    for (pio <- pIOPltf) {
      if (pio.usePlic) {
        pl = pl + 1
      }
    }

    return pl
  }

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
  
  def nGpio: Int = {
    var g: Int = 0

    for (pio <- pIOPltf) {
      g = g + pio.nGpio
    }

    return g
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
  
  def nI2cChannel: Array[Int] = {
    var target: Array[Int] = Array()

    for (pio <- pIOPltf) {
      for (i <- 0 until pio.nI2c) {
        target = target :+ pio.nI2cChannel(i)
      }
    }

    return target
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

    nDepth = 4
  )

  def pAxi4: Axi4Params = pMilkAxi4.pAxi4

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

  def pMilkMig: MilkMigParams = new MilkMigConfig (
    pPort = if (useDisplay) {
      Array(pBus, pDisplayMilk)      
    } else {
      Array(pBus)
    }                                   ,

    nAddrBase = nMigAddrBase            ,
    nByte = nMigByte                    ,
    nDataByte = nMigDataByte            ,

    nReqFifoDepth = nMigReqFifoDepth    ,
    nAckFifoDepth = nMigAckFifoDepth    ,
    nReadFifoDepth = nMigReadFifoDepth
  )

  def pMig: MigParams = pMilkMig.pMig

  // ******************************
  //            MEMORY
  // ******************************
  // ------------------------------
  //             BOOT
  // ------------------------------
  def useBoot: Boolean
  def nBootAddrBase: String
  def nBootByte: String

  def pBoot: MilkRamParams = new MilkRamConfig (
    pPort     = Array(pBus, pBus)       ,

    isSim     = isSim                   ,
    hasSimRam = hasSimMem               ,

    initFile  = "boot.mem"              ,
    isRom     = true                    ,
    nAddrBase = nBootAddrBase           ,
    useReqReg = false                   ,
    nByte     = nBootByte
  ) 

  // ------------------------------
  //             PROM
  // ------------------------------
  def usePRom: Boolean
  def nPRomAddrBase: String
  def nPRomByte: String

  def pPRom: MilkRamParams = new MilkRamConfig (
    pPort     = Array(pBus, pBus)       ,

    isSim     = isSim                   ,
    hasSimRam = hasSimMem               ,

    initFile  = "prom.mem"              ,
    isRom     = true                    ,
    nAddrBase = nPRomAddrBase           ,
    useReqReg = false                   ,
    nByte     = nPRomByte
  )  

  // ------------------------------
  //             PRAM
  // ------------------------------
  def usePRam: Boolean
  def nPRamAddrBase: String
  def nPRamByte: String

  def pPRam: MilkRamParams = new MilkRamConfig (
    pPort     = Array(pBus, pBus)       ,

    isSim     = isSim                   ,
    hasSimRam = hasSimMem               ,

    initFile  = "pram.mem"             ,
    isRom     = false                   ,
    nAddrBase = nPRamAddrBase           ,
    useReqReg = false                   ,  
    nByte     = nPRamByte               
  )

  // ******************************
  //          INTERCONNECT
  // ******************************
  def pBusCross: MilkCrossbarParams = new MilkCrossbarConfig (
    pMaster = pBPort                    ,
    useRound = true                     ,
    useMem = true                       ,
    pMem        = {
      var pmem = Array[MilkMemParams]()
      if (useBoot) {
        pmem = pmem :+ pBoot
        pmem = pmem :+ pBoot
      }
      if (usePRom) {
        pmem = pmem :+ pPRom
        pmem = pmem :+ pPRom
      }
      if (usePRam) {
        pmem = pmem :+ pPRam
        pmem = pmem :+ pPRam
      }
      for (pio <- pIOPltf) {
        pmem = pmem :+ pio
      }     
      if (useDisplay) {
        pmem = pmem :+ pDisplay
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
      if (useMig) {
        pmem = pmem :+ pMilkMig
      }
      pmem
    }                                   ,
    nDefault = 0                        ,
    nBus = 0                            ,
    
    isSim = isSim                       ,  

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
  hasSimMem: Boolean,

  pcBoot: String,

  // ------------------------------
  //          CORE MAPPING
  // ------------------------------
  nIOCoreAddrBase: String,
  useCRom: Boolean,
  nCRomAddrBase: String,
  nCRomByte: String,
  isCRomType: Array[String],
  useCRam: Boolean,
  nCRamAddrBase: String,
  nCRamByte: String,
  isCRamType: Array[String],
  pPmaInit: Array[PmaInitParams],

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
  //            DISPLAY
  // ******************************
  useDisplay: Boolean,
  nDisplayAddrBase: String,
  nDisplayDataByte: Int,
  nDisplayMilkDepth: Int,
  hasDisplayVgaRes: Array[String],
  nDisplayVgaDepth: Int,

  // ******************************
  //              I/Os
  // ******************************
  pIOPltf: Array[IOPltfParams],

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

  // ------------------------------
  //              MIG
  // ------------------------------
  useMig: Boolean,
  nMigAddrBase: String,
  nMigByte: String,
  nMigDataByte: Int,
  nMigReqFifoDepth: Int,
  nMigAckFifoDepth: Int,
  nMigReadFifoDepth: Int,

  // ******************************
  //             MEMORY
  // ******************************
  // ------------------------------
  //             BOOT
  // ------------------------------
  useBoot: Boolean,
  nBootAddrBase: String,
  nBootByte: String,

  // ------------------------------
  //             PROM
  // ------------------------------
  usePRom: Boolean,
  nPRomAddrBase: String,
  nPRomByte: String,

  // ------------------------------
  //             PRAM
  // ------------------------------
  usePRam: Boolean,
  nPRamAddrBase: String,
  nPRamByte: String
) extends EstiveParams