/*
 * File: params.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-08-21 10:20:46 am                                       *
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
trait CheptelParams extends GenSeedParams {      
  // ------------------------------
  //              CORE
  // ------------------------------
  def pCore: Array[CoreParams]
  def pHart: Array[CoreParams] = {
    var v_ph: Array[CoreParams] = Array()
    for (pc <- pCore) {
      for (h <- 0 until pc.nHart) {
        v_ph = v_ph :+ pc
      }      
    }
    return v_ph
  }
  
  def nBetizu: Int = {
    var v_n: Int = 0
    for (pc <- pCore) {
      if (pc.name == "Betizu") {
        v_n = v_n + 1
      }
    }
    return v_n
  }
  def nAubrac: Int = {
    var v_n: Int = 0
    for (pc <- pCore) {
      if (pc.name == "Aubrac") {
        v_n = v_n + 1
      }
    }
    return v_n
  }
  def nSalers: Int = {
    var v_n: Int = 0
    for (pc <- pCore) {
      if (pc.name == "Salers") {
        v_n = v_n + 1
      }
    }
    return v_n
  }
  def nCore: Int = pCore.size
  def nIdHart: Array[String] = {
    var v_i: Array[String] = Array()
    for (pc <- pCore) {
      v_i = Array.concat(v_i, pc.nIdHart)
    }
    return v_i
  }
  def nHart: Int = pHart.size
  def nContext: Int = {
    var v_x: Int = 0
    for (c <- 0 until nCore) {
      v_x = v_x + pCore(c).nContext
    }
    return v_x
  }
  def pMPort: Array[MilkParams] = {
    var v_pmp: Array[MilkParams] = Array()
    for (c <- 0 until nCore) {
      if (pCore(c).nIPort > 0) v_pmp = Array.concat(v_pmp, pCore(c).pIPort)
      if (pCore(c).nDPort > 0) v_pmp = Array.concat(v_pmp, pCore(c).pDPort)
      if (pCore(c).nMPort > 0) v_pmp = Array.concat(v_pmp, pCore(c).pMPort)
    }
    return v_pmp
  }
  def nMPort: Int = pMPort.size

  // ------------------------------
  //             GLOBAL
  // ------------------------------
  def isSim: Boolean = {
    var v_sim: Boolean = false
    for (c <- 0 until nCore) {
      if (pCore(c).isSim) {
        v_sim = true
      }
    }
    return v_sim
  }
  
  def nAddrBit: Int = {
    var v_a: Int = 0
    for (c <- 0 until nCore) {
      if (pCore(c).nAddrBit > v_a) {
        v_a = pCore(c).nAddrBit
      }
    }
    return v_a
  }
  def nInstrBit: Int = {
    var v_i: Int = 0
    for (c <- 0 until nCore) {
      if (pCore(c).nInstrBit > v_i) {
        v_i = pCore(c).nInstrBit
      }
    }
    return v_i
  }
  def nDataBit: Int = {
    var v_d: Int = 0
    for (c <- 0 until nCore) {
      if (pCore(c).nDataBit > v_d) {
        v_d = pCore(c).nDataBit
      }
    }
    return v_d
  }
  def nCommit: Int = {
    var v_co: Int = 0
    for (c <- 0 until nCore) {
      v_co = v_co + pCore(c).nCommit
    }
    return v_co
  }

  // ------------------------------
  //              I/O
  // ------------------------------
  def nIhcInHart: Array[Int] = {
    var v_ihc: Array[Int] = Array()
    for (pc <- pCore) {
      v_ihc = Array.concat(v_ihc, pc.nIhcInHart)
    }
    return v_ihc
  }
  def pIhcIn: Array[Array[IhcLinkParams]] = {
    var v_ihc: Array[Array[IhcLinkParams]] = Array()
    for (pc <- pCore) {
      v_ihc = Array.concat(v_ihc, pc.pIhcIn)
    }
    return v_ihc
  }
  def nIhcOutHart: Array[Int] = {
    var v_ihc: Array[Int] = Array()
    for (pc <- pCore) {
      v_ihc = Array.concat(v_ihc, pc.nIhcOutHart)
    }
    return v_ihc
  }
  def pIhcOut: Array[Array[IhcLinkParams]] = {
    var v_ihc: Array[Array[IhcLinkParams]] = Array()
    for (pc <- pCore) {
      v_ihc = Array.concat(v_ihc, pc.pIhcOut)
    }
    return v_ihc
  }
  
  def nIrqBusBit: Int = {
    var v_i: Int = 0
    for (c <- 0 until nCore) {
      if (pCore(c).nIrqBusBit > v_i) {
        v_i = pCore(c).nIrqBusBit
      }
    }
    return v_i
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
