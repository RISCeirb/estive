/*
 * File: params.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-07-31 09:07:38 am                                       *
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
import herd.io.pltf.plic._
import herd.io.pltf.swirq._
import herd.io.dma._
import herd.io.display._
import herd.io.periph._
import herd.io.periph.advtimer.{AdvTimerAbs}
import herd.io.periph.eth.{EthMacAbs}
import herd.io.periph.gpio32.{Gpio32Abs}
import herd.io.periph.i2c.{I2cAbs}
import herd.io.periph.ps2.{Ps2KeyboardAbs}
import herd.io.periph.rorng.{RORngAbs}
import herd.io.periph.scan7s.{Scan7sAbs}
import herd.io.periph.spi.{SpiAbs}
import herd.io.periph.timer.{TimerAbs}
import herd.io.periph.uart.{UartAbs}
import herd.io.periph.d32.{D32Abs}


// ******************************
//           PARAMETERS
// ****************************** 
trait EstiveParams extends GenParams {    
  // ------------------------------
  //             COMMON
  // ------------------------------ 
  def isSim: Boolean  
  def hasSimMem: Boolean

  // ------------------------------
  //            CHEPTEL            
  // ------------------------------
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
  def nIdHart: Array[String] = {
    var a: Array[String] = Array()
    for (pc <- pCore) {
      a = Array.concat(a, pc.nIdHart)     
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

  // ------------------------------
  //             GLOBAL
  // ------------------------------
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

  // ------------------------------
  //              DMA
  // ------------------------------
  def aDma: Array[DmaAbs]
  def nDma: Int = aDma.size
  def pDma: Array[DmaParams] = {
    var v_pd: Array[DmaParams] = Array()

    for (pd <- 0 until nDma) {
      v_pd = v_pd :+ DmaConfig (
        isSim = isSim,

        nAddrBit = nAddrBit,

        pAbs = aDma(pd)
      )
    }

    return v_pd
  }

  // ------------------------------
  //            DISPLAY
  // ------------------------------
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

  // ------------------------------
  //              BUS
  // ------------------------------
  def pBPort: Array[MilkParams] = {
    var pb = Array[MilkParams]()

    for (d <- 0 until nDma) {
      pb = pb :+ pDma(d).pMilk
      pb = pb :+ pDma(d).pMilk

    }
    pb = Array.concat(pb, pMPort)

    return pb
  }
  def nBPort: Int = pBPort.size
  def pBus: MilkParams = MILK.node(pBPort)

  // ------------------------------
  //              I/Os
  // ------------------------------
  def aIOPltf: Array[IOPltfAbs]
  def nIOPltf: Int = aIOPltf.size
  def pIOPltf: Array[IOPltfParams] = {
    var v_piop: Array[IOPltfParams] = Array()

    for (iop <- 0 until nIOPltf) {
      v_piop = v_piop :+ IOPltfConfig (
        pPort = Array(pBus),

        isSim = isSim,

        nContext = nContext,
        nAddrBit = nAddrBit,

        pAbs = aIOPltf(iop)
      )
    }
    return v_piop
  }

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
    var v_g32: Int = 0

    for (pio <- pIOPltf) {
      v_g32 = v_g32 + pio.nGpio32
    }

    return v_g32
  }
  
  def nSpi: Int = {
    var v_s: Int = 0

    for (pio <- pIOPltf) {
      v_s = v_s + pio.nSpi
    }

    return v_s
  }  
  def nSpiSlave: Array[Int] = {
    var v_slave: Array[Int] = Array()

    for (pio <- pIOPltf) {
      for (ps <- pio.pSpi) {
        v_slave = v_slave :+ ps.nSlave
      }
    }

    return v_slave
  }
  
  def nUart: Int = {
    var v_u: Int = 0

    for (pio <- pIOPltf) {
      v_u = v_u + pio.nUart
    }

    return v_u
  }
  
  def nI2c: Int = {
    var v_i: Int = 0

    for (pio <- pIOPltf) {
      v_i = v_i + pio.nI2c
    }

    return v_i
  }  
  def nI2cChannel: Array[Int] = {
    var v_ic: Array[Int] = Array()

    for (pio <- pIOPltf) {
      for (pi <- pio.pI2c) {
        v_ic = v_ic :+ pi.nChannel
      }
    }

    return v_ic
  }
  
  def nScan7s: Int = {
    var v_s7: Int = 0

    for (pio <- pIOPltf) {
      v_s7 = v_s7 + pio.nScan7s
    }

    return v_s7
  }
  
  def nPs2Keyboard: Int = {
    var v_pk: Int = 0

    for (pio <- pIOPltf) {
      v_pk = v_pk + pio.nPs2Keyboard
    }

    return v_pk
  }
  
  def nEthMac: Int = {
    var em: Int = 0

    for (pio <- pIOPltf) {
      em = em + pio.nEthMac
    }

    return em
  }
  
  def nD32: Int = {
    var v_d32: Int = 0

    for (pio <- pIOPltf) {
      v_d32 = v_d32 + pio.nD32
    }

    return v_d32
  }

  // ------------------------------
  //           INTERFACE
  // ------------------------------
  def aIntf: Array[MilkIntfAbs]

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  //             ASRAM
  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  def aMilkASram: Array[MilkASramAbs] = {
    var v_aas = Array[MilkASramAbs]()

    for (ai <- aIntf) {
      if (ai.name == "MilkASram") {
        v_aas = v_aas :+ ai.asInstanceOf[MilkASramAbs]
      }
    }

    return v_aas
  }
  def nMilkASram: Int = aMilkASram.size
  def pMilkASram: Array[MilkASramParams] = {
    var v_pas: Array[MilkASramParams] = Array()

    for (as <- 0 until nMilkASram) {
      v_pas = v_pas :+ MilkASramConfig (
        pPort = Array(pBus),

        pAbs = aMilkASram(as)
      )
    }

    return v_pas
  }
  def pASram: Array[ASramParams] = {
    var v_pas: Array[ASramParams] = Array()

    for (as <- 0 until nMilkASram) {
      v_pas = v_pas :+ pMilkASram(as).pASram
    }

    return v_pas
  }

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  //             AXI4
  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  def aMilkAxi4: Array[MilkAxi4Abs] = {
    var v_aa4 = Array[MilkAxi4Abs]()

    for (ai <- aIntf) {
      if (ai.name == "MilkAxi4") {
        v_aa4 = v_aa4 :+ ai.asInstanceOf[MilkAxi4Abs]
      }
    }

    return v_aa4
  }
  def nMilkAxi4: Int = aMilkAxi4.size
  def pMilkAxi4: Array[MilkAxi4Params] = {
    var v_pa4: Array[MilkAxi4Params] = Array()

    for (a4 <- 0 until nMilkAxi4) {
      v_pa4 = v_pa4 :+ MilkAxi4Config (
        pPort = Array(pBus),

        pAbs = aMilkAxi4(a4)
      )
    }

    return v_pa4
  }
  def pAxi4: Array[Axi4Params] = {
    var v_pa4: Array[Axi4Params] = Array()

    for (a4 <- 0 until nMilkAxi4) {
      v_pa4 = v_pa4 :+ pMilkAxi4(a4).pAxi4
    }

    return v_pa4
  }

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  //              MIG
  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  def aMilkMig: Array[MilkMigAbs] = {
    var v_am = Array[MilkMigAbs]()

    for (ai <- aIntf) {
      if (ai.name == "MilkMig") {
        v_am = v_am :+ ai.asInstanceOf[MilkMigAbs]
      }
    }

    return v_am
  }
  def nMilkMig: Int = aMilkMig.size
  def pMilkMig: Array[MilkMigParams] = {
    var v_pm: Array[MilkMigParams] = Array()

    for (m <- 0 until nMilkMig) {
      v_pm = v_pm :+ MilkMigConfig (
        pPort = if ((m == 0) && useDisplay) {
          Array(pBus, pDisplayMilk)
        } else {
          Array(pBus)
        },

        pAbs = aMilkMig(m)
      )
    }

    return v_pm
  }
  def pMig: Array[MigParams] = {
    var v_pm: Array[MigParams] = Array()

    for (m <- 0 until nMilkMig) {
      v_pm = v_pm :+ pMilkMig(m).pMig
    }

    return v_pm
  }

  // ------------------------------
  //            MEMORY
  // ------------------------------
  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  //             BOOT
  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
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

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  //             PROM
  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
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

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  //             PRAM
  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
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

  // ------------------------------
  //          INTERCONNECT
  // ------------------------------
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
      for (iop <- 0 until nIOPltf) {
        pmem = pmem :+ pIOPltf(iop)
      }    
      if (useDisplay) {
        pmem = pmem :+ pDisplay
      }  
      for (d <- 0 until nDma) {
        pmem = pmem :+ pDma(d)
      }
      for (as <- 0 until nMilkASram) {
        pmem = pmem :+ pMilkASram(as)
      }
      for (a4 <- 0 until nMilkAxi4) {
        pmem = pmem :+ pMilkAxi4(a4)
      }
      for (m <- 0 until nMilkMig) {
        pmem = pmem :+ pMilkMig(m)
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


// ******************************
//             CONFIG
// ******************************
case class EstiveConfig (  
  // ------------------------------
  //            COMMON
  // ------------------------------ 
  isSim: Boolean,  
  hasSimMem: Boolean,

  // ------------------------------
  //            CHEPTEL            
  // ------------------------------
  pCheptel: Array[CheptelParams],

  // ------------------------------
  //              DMA
  // ------------------------------
  aDma: Array[DmaAbs],

  // ------------------------------
  //            DISPLAY
  // ------------------------------
  useDisplay: Boolean,
  nDisplayAddrBase: String,
  nDisplayDataByte: Int,
  nDisplayMilkDepth: Int,
  hasDisplayVgaRes: Array[String],
  nDisplayVgaDepth: Int,

  // ------------------------------
  //              I/Os
  // ------------------------------
  aIOPltf: Array[IOPltfAbs],

  // ------------------------------
  //           INTERFACE
  // ------------------------------
  aIntf: Array[MilkIntfAbs],

  // ------------------------------
  //             MEMORY
  // ------------------------------
  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  //             BOOT
  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  useBoot: Boolean,
  nBootAddrBase: String,
  nBootByte: String,

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  //             PROM
  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  usePRom: Boolean,
  nPRomAddrBase: String,
  nPRomByte: String,

  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  //             PRAM
  // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
  usePRam: Boolean,
  nPRamAddrBase: String,
  nPRamByte: String
) extends EstiveParams

// ******************************
//             OBJECT
// ******************************
object EstiveConfig {
  def apply(
    // ------------------------------
    //            COMMON
    // ------------------------------ 
    isSim: Boolean = true,
    hasSimMem: Boolean = true,

    // ------------------------------
    //            CHEPTEL
    // ------------------------------
    pCheptel: Array[CheptelParams] = Array(
      CheptelConfig.Default
    ),

    // ------------------------------
    //              DMA
    // ------------------------------
    aDma: Array[DmaAbs] = Array(),

    // ------------------------------
    //            DISPLAY
    // ------------------------------
    useDisplay: Boolean = false,
    nDisplayAddrBase: String = "h1e000000",
    nDisplayDataByte: Int = 16,
    nDisplayMilkDepth: Int = 16,
    hasDisplayVgaRes: Array[String] = Array(
      "640x480p 60Hz"
    ),
    nDisplayVgaDepth: Int = 16,

    // ------------------------------
    //              I/Os
    // ------------------------------
    aIOPltf: Array[IOPltfAbs] = Array(
      new IOPltfAbs (
        nAddrBase = "h18000000",
        useReqReg = true,
        nIrqBusBit = 32,
        aPlic = new PlicAbs(
          nMMapOffset = "h00000000",
          nPrio = 8
        ),
        aSwIrq = new SwIrqAbs(
          nMMapOffset = "h04000000"
        ),
        aPeriph = Array(
          new AdvTimerAbs (
            nMMapOffset = "h04010000",
            nIrqMap = 1,
          ),
          new AdvTimerAbs (
            nMMapOffset = "h04010080",
            nIrqMap = 2,
          ),
          new Gpio32Abs (
            nMMapOffset = "h04011000",
          ),
          new UartAbs (
            nMMapOffset = "h04012400",
            nBufferDepth = 8,
            nFilter = 0,
          ),
          new D32Abs (
            nMMapOffset = "h04800000",
            nBufferDepth = 8,
          ),
        )
      ),
    ),

    // ------------------------------
    //           INTERFACE
    // ------------------------------
    aIntf: Array[MilkIntfAbs] = Array(),

    // ------------------------------
    //             MEMORY
    // ------------------------------
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    //             BOOT
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    useBoot: Boolean = true,
    nBootAddrBase: String = "h04000000",
    nBootByte: String = "h00040000",

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    //             PROM
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    usePRom: Boolean = true,
    nPRomAddrBase: String = "h08000000",
    nPRomByte: String = "h00040000",

    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    //             PRAM
    // ~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~
    usePRam: Boolean = true,
    nPRamAddrBase: String = "h0c000000",
    nPRamByte: String = "h00040000"
  ): EstiveConfig = new EstiveConfig(
    isSim = isSim,
    hasSimMem = hasSimMem,

    pCheptel = pCheptel,

    aDma = aDma,

    useDisplay = useDisplay,
    nDisplayAddrBase = nDisplayAddrBase,
    nDisplayDataByte = nDisplayDataByte,
    nDisplayMilkDepth = nDisplayMilkDepth,
    hasDisplayVgaRes = hasDisplayVgaRes,
    nDisplayVgaDepth = nDisplayVgaDepth,

    aIOPltf = aIOPltf,

    aIntf = aIntf,

    useBoot = useBoot,
    nBootAddrBase = nBootAddrBase,
    nBootByte = nBootByte,

    usePRom = usePRom,
    nPRomAddrBase = nPRomAddrBase,
    nPRomByte = nPRomByte,

    usePRam = usePRam,
    nPRamAddrBase = nPRamAddrBase,
    nPRamByte = nPRamByte
  )

  def Default: EstiveParams = EstiveConfig()
}