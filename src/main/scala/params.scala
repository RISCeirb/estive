/*
 * File: params.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-03-07 03:43:21 pm                                       *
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
  def nScratchMemAddrBase: String
  def nScratchMemByte: String
  def nUnCacheAddrBase: String
  def nUnCacheByte: String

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
  def hasPlow: String = {
    var has: String = "NO"
    for (c <- 0 until nCore) {
      if ((has == "NOPIPE") || (pCore(c).hasPlow == "NOPIPE")) {
        has = "NOPIPE"
      } else if ((has == "DUAL") || (pCore(c).hasPlow == "DUAL")) {
        has = "DUAL"
      } else {
        has = "NO"
      }
    }
    has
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
    nDataByte = nDmaByte,

    useHw = useHw,
    hasPlow = hasPlow
  )

  def pDma: DmaParams = new DmaConfig (
    pMilk = pDmaMilk,
    pPort = Array(pBus),

    nAddrBase = nDmaAddrBase,

    useHw = useHw,
    hasPlow = hasPlow,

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
    nDataByte = nDisplayDataByte,

    useHw = false,
    hasPlow = "NO"
  )

  def pDisplay: DisplayParams = new DisplayConfig (
    pMilk = pDisplayMilk,
    pPort = Array(pBus),

    nAddrBase = nDisplayAddrBase,

    useHw = useHw,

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

    useHw = useHw,
    hasPlow = hasPlow,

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
    hasPlow = hasPlow         ,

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

    useHw = useHw                       ,
    hasPlow = hasPlow                   ,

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
  def nBootAddrBase: String
  def nBootByte: String

  def pBoot: MilkRamParams = new MilkRamConfig (
    pPort     = Array(pBus, pBus)       ,

    isSim     = isSim                   ,
    hasSimRam = hasSimMem               ,

    useHw     = useHw                   ,
    hasPlow   = hasPlow                 ,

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
    hasPlow   = hasPlow                 ,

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
    hasPlow   = hasPlow                 ,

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

    useHw = useHw                       ,
    hasPlow = hasPlow                   ,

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
  nScratchMemAddrBase: String,
  nScratchMemByte: String,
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