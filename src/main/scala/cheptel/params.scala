/*
 * File: params.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-08-14 10:04:33 pm                                       *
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

import herd.common.core._
import herd.common.gen._
import herd.common.mem.milk._
import herd.core.aubrac._
import herd.core.betizu._
import herd.core.salers._


// ******************************
//           PARAMETERS
// ******************************
trait CheptelParams extends GenParams {      
  // ------------------------------
  //              CORE
  // ------------------------------
  def pCore: Array[CoreParams]
  def pHart: Array[CoreParams] = {
    var ph: Array[CoreParams] = Array()
    for (pc <- pCore) {
      for (h <- 0 until pc.nHart) {
        ph = ph :+ pc
      }      
    }
    return ph
  }
  
  def nBetizu: Int = {
    var n: Int = 0
    for (pc <- pCore) {
      if (pc.name == "Betizu") {
        n = n + 1
      }
    }
    return n
  }
  def nAubrac: Int = {
    var n: Int = 0
    for (pc <- pCore) {
      if (pc.name == "Aubrac") {
        n = n + 1
      }
    }
    return n
  }
  def nSalers: Int = {
    var n: Int = 0
    for (pc <- pCore) {
      if (pc.name == "Salers") {
        n = n + 1
      }
    }
    return n
  }
  def nCore: Int = pCore.size
  def nIdHart: Array[String] = {
    var a: Array[String] = Array()
    for (pc <- pCore) {
      a = Array.concat(a, pc.nIdHart)     
    }
    return a
  }
  def nHart: Int = pHart.size
  def nContext: Int = {
    var x: Int = 0
    for (c <- 0 until nCore) {
      x = x + pCore(c).nContext
    }
    return x
  }
  def pMPort: Array[MilkParams] = {
    var pmp: Array[MilkParams] = Array()
    for (c <- 0 until nCore) {
      if (pCore(c).nIPort > 0) pmp = Array.concat(pmp, pCore(c).pIPort)
      if (pCore(c).nDPort > 0) pmp = Array.concat(pmp, pCore(c).pDPort)
      if (pCore(c).nMPort > 0) pmp = Array.concat(pmp, pCore(c).pMPort)  
    }
    return pmp
  }
  def nMPort: Int = pMPort.size

  // ------------------------------
  //             GLOBAL
  // ------------------------------
  def isSim: Boolean = {
    var sim: Boolean = false
    for (c <- 0 until nCore) {
      if (pCore(c).isSim) {
        sim = true
      }
    }
    return sim 
  }
  
  def nAddrBit: Int = {
    var bit: Int = 0
    for (c <- 0 until nCore) {
      if (pCore(c).nAddrBit > bit) {
        bit = pCore(c).nAddrBit
      }
    }
    return bit
  }
  def nInstrBit: Int = {
    var bit: Int = 0
    for (c <- 0 until nCore) {
      if (pCore(c).nInstrBit > bit) {
        bit = pCore(c).nInstrBit
      }
    }
    return bit
  }
  def nDataBit: Int = {
    var bit: Int = 0
    for (c <- 0 until nCore) {
      if (pCore(c).nDataBit > bit) {
        bit = pCore(c).nDataBit
      }
    }
    return bit
  }
  def nCommit: Int = {
    var co: Int = 0
    for (c <- 0 until nCore) {
      co = co + pCore(c).nCommit
    }
    return co
  }  

  def nIhcInHart: Array[Int] = {
    var a: Array[Int] = Array()
    for (pc <- pCore) {
      a = Array.concat(a, pc.nIhcInHart)
    }
    return a
  }
  def pIhcIn: Array[Array[IhcLinkParams]] = {
    var a: Array[Array[IhcLinkParams]] = Array()
    for (pc <- pCore) {
      a = Array.concat(a, pc.pIhcIn)
    }
    return a
  }
  def nIhcOutHart: Array[Int] = {
    var a: Array[Int] = Array()
    for (pc <- pCore) {
      a = Array.concat(a, pc.nIhcOutHart)
    }
    return a
  }
  def pIhcOut: Array[Array[IhcLinkParams]] = {
    var a: Array[Array[IhcLinkParams]] = Array()
    for (pc <- pCore) {
      a = Array.concat(a, pc.pIhcOut)
    }
    return a
  }
  
  def nIrqBusBit: Int = {
    var bit: Int = 0
    for (c <- 0 until nCore) {
      if (pCore(c).nIrqBusBit > bit) {
        bit = pCore(c).nIrqBusBit
      }
    }
    return bit
  }

  // ******************************
  //            GENERIC
  // ******************************
  def useHw: Boolean = {
    var v_use: Boolean = false
    for (c <- 0 until nCore) {
      if (pCore(c).useHw) {
        v_use = true
      }
    }
    return v_use
  }
  def usePlow: Boolean = {
    var v_use: Boolean = false
    for (c <- 0 until nCore) {
      if (pCore(c).usePlow) {
        v_use = true
      }
    }
    return v_use
  }
  def hasPlowExec: Boolean = {
    var v_has: Boolean = false
    for (c <- 0 until nCore) {
      if (pCore(c).hasPlowExec) {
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
    for (c <- 0 until nCore) {
      if (pCore(c).usePlowRnd) {
        v_is = true
      }
    }
    return v_is
  }
}

// ******************************
//             CONFIG
// ******************************
case class CheptelConfig (  
  // ------------------------------
  //              CORE
  // ------------------------------
  pCore: Array[CoreParams]
) extends CheptelParams

// ******************************
//             OBJECT
// ******************************
object CheptelConfig {
  def apply(
    pCore: Array[CoreParams] = Array(
      AubracConfig.Default
    )
  ): CheptelConfig = new CheptelConfig(
    pCore = pCore
  )

  def Default: CheptelParams = CheptelConfig()
}
