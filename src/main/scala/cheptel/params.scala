/*
 * File: params.scala                                                          *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-01-17 10:24:13 pm                                       *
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
import herd.core.aubrac._
import herd.core.salers._
import herd.core.abondance._


trait CheptelParams extends GenParams {      
  // ******************************
  //             CORE
  // ******************************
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
  def pMPort: Array[MilkParams] = {
    var pcp: Array[MilkParams] = Array()
    for (c <- 0 until nCore) {
      if (pCore(c).nIPort > 0) pcp = Array.concat(pcp, pCore(c).pIPort)
      if (pCore(c).nDPort > 0) pcp = Array.concat(pcp, pCore(c).pDPort)
      if (pCore(c).nMPort > 0) pcp = Array.concat(pcp, pCore(c).pMPort)  
    }
    return pcp
  }
  def nMPort: Int = pMPort.size

  // ******************************
  //            GLOBAL
  // ******************************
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

  // ******************************
  //            CHAMP
  // ******************************
  def useChamp: Boolean = {
    var use: Boolean = false
    for (c <- 0 until nCore) {
      if (pCore(c).useChamp) {
        use = true
      }
    }
    return use 
  }
  def nChampTrapLvl: Int = {
    var lvl: Int = 0
    for (c <- 0 until nCore) {
      if (pCore(c).nChampTrapLvl > lvl) {
        lvl = pCore(c).nChampTrapLvl
      }
    }
    return lvl    
  }
  def useField: Boolean = useChamp
  def nField: Int = {
    var f: Int = 0
    for (c <- 0 until nCore) {
      f = f + pCore(c).nField
    }
    return f
  }
  def multiField: Boolean = true
  def nPart: Int = {
    var pa: Int = 0
    for (c <- 0 until nCore) {
      pa = pa + pCore(c).nPart
    }
    return pa
  }

  // ******************************
  //            GENERIC
  // ******************************
  def useHw: Boolean = {
    var use: Boolean = false
    for (c <- 0 until nCore) {
      if (pCore(c).useHw) {
        use = true
      }
    }
    return use 
  }
}

case class CheptelConfig (  
  // ******************************
  //             CORE
  // ******************************
  pAubrac: Array[AubracParams],
  pSalers: Array[SalersParams],
  pAbondance: Array[AbondanceParams]
) extends CheptelParams
