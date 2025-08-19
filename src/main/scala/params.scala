/*
 * File: params.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-08-18 09:31:28 pm                                       *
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
  //            GENERIC
  // ------------------------------
  def useHw: Boolean = {
    var v_use: Boolean = false
    for (ce <- 0 until nCheptel) {
      if (pCheptel(ce).useHw) {
        v_use = true
      }
    }
    return v_use
  }
  def usePlow: Boolean = {
    var v_use: Boolean = false
    for (ce <- 0 until nCheptel) {
      if (pCheptel(ce).usePlow) {
        v_use = true
      }
    }
    return v_use
  }
  def hasPlowExec: Boolean = {
    var v_has: Boolean = false
    for (ce <- 0 until nCheptel) {
      if (pCheptel(ce).hasPlowExec) {
        v_has = true
      }
    }
    return v_has
  }
  def hasPlowHard: String = {
    var v_has: String = ""
    for (c <- 0 until nCore) {
      if ((v_has == "NOPIPE") || (pCore(c).hasPlowHard == "NOPIPE")) {
        v_has = "NOPIPE"
      } else if ((v_has == "DUP") || (pCore(c).hasPlowHard == "DUP")) {
        v_has = "DUP"
      } else {
        v_has = ""
      }
    }
    return v_has
  }
  def usePlowRnd: Boolean = {
    var v_is: Boolean = false
    for (ce <- 0 until nCheptel) {
      if (pCheptel(ce).usePlowRnd) {
        v_is = true
      }
    }
    return v_is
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

        useHw = useHw,
        usePlow = usePlow,
        hasPlowExec = hasPlowExec,
        hasPlowHard = hasPlowHard,
        usePlowRnd = usePlowRnd,

        pAbs = aDma(pd)
      )
    }

    return v_pd
  }

  // ------------------------------
  //            DISPLAY
  // ------------------------------
  def aDisplay: DisplayAbs
  def useDisplay: Boolean = (aDisplay != null)
  def pDisplay: DisplayParams = {
    if (useDisplay) {
      DisplayConfig (
        pPort = Array(pBus),

        isSim = isSim,

        nAddrBit = nAddrBit,

        pAbs = aDisplay
      )
    } else {
      null
    }
  }
  def useVga: Boolean = useDisplay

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
  //              I/O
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
          Array(pBus, pDisplay.pMilk)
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
  def aMem: Array[MilkRamAbs]
  def nMem: Int = aMem.size
  def pMem: Array[MilkRamParams] = {
    var v_pm: Array[MilkRamParams] = Array()

    for (m <- 0 until nMem) {
      v_pm = v_pm :+ MilkRamConfig (
        pPort = Array(pBus, pBus),

        isSim = isSim,
        hasSimRam = hasSimMem,

        useHw = useHw,
        usePlow = usePlow,
        hasPlowExec = hasPlowExec,
        hasPlowHard = hasPlowHard,
        usePlowRnd = usePlowRnd,

        pAbs = aMem(m)
      )
    }

    return v_pm
  }

  // ------------------------------
  //          INTERCONNECT
  // ------------------------------
  def pBusCross: MilkCrossbarParams = new MilkCrossbarConfig (
    pMaster = pBPort,
    useRound = true,
    useMem = true,
    pMem = {
      var v_pm = Array[MilkMemParams]()
      for (m <- 0 until nMem) {
        v_pm = v_pm :+ pMem(m)
        v_pm = v_pm :+ pMem(m)
      }
      for (iop <- 0 until nIOPltf) {
        v_pm = v_pm :+ pIOPltf(iop)
      }
      if (useDisplay) {
        v_pm = v_pm :+ pDisplay
      }
      for (d <- 0 until nDma) {
        v_pm = v_pm :+ pDma(d)
      }
      for (as <- 0 until nMilkASram) {
        v_pm = v_pm :+ pMilkASram(as)
      }
      for (a4 <- 0 until nMilkAxi4) {
        v_pm = v_pm :+ pMilkAxi4(a4)
      }
      for (m <- 0 until nMilkMig) {
        v_pm = v_pm :+ pMilkMig(m)
      }
      v_pm
    },
    nDefault = 0,
    nBus = 0,

    isSim = isSim,
    
    useHw = useHw,
    usePlow = usePlow,
    hasPlowExec = hasPlowExec,
    hasPlowHard = hasPlowHard,
    usePlowRnd = usePlowRnd,

    nDepth = 4,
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
  aDisplay: DisplayAbs,

  // ------------------------------
  //              I/O
  // ------------------------------
  aIOPltf: Array[IOPltfAbs],

  // ------------------------------
  //           INTERFACE
  // ------------------------------
  aIntf: Array[MilkIntfAbs],

  // ------------------------------
  //             MEMORY
  // ------------------------------
  aMem: Array[MilkRamAbs],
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
    aDisplay: DisplayAbs = null,

    // ------------------------------
    //              I/O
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
    aMem: Array[MilkRamAbs] = Array(
      MilkRamAbs (
        rename = "BOOT",

        initFile = "boot.hex",
        nAddrBase = "h04000000",
        hasData = "RX",
        nByte = "h00040000",

        useReqReg = false
      ),
      MilkRamAbs (
        rename = "PROM",

        initFile = "prom.hex",
        nAddrBase = "h08000000",
        hasData = "RX",
        nByte = "h00040000",

        useReqReg = false
      ),
      MilkRamAbs (
        rename = "PRAM",

        initFile = "",
        nAddrBase = "h0c000000",
        hasData = "RWX",
        nByte = "h00040000",
        
        useReqReg = false
      )
    ),
  ): EstiveConfig = new EstiveConfig(
    isSim = isSim,
    hasSimMem = hasSimMem,

    pCheptel = pCheptel,

    aDma = aDma,

    aDisplay = aDisplay,

    aIOPltf = aIOPltf,

    aIntf = aIntf,

    aMem = aMem
  )

  def Default: EstiveParams = EstiveConfig()
}