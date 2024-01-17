/*
 * File: bus.scala                                                             *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-01-17 10:47:22 am                                       *
 * Modified By: Mathieu Escouteloup                                            *
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


package herd.pltf.estive 

import chisel3._
import chisel3.util._

import herd.common.core.{HartDbgBus}
import herd.core.aubrac.{AubracDbgBus}
import herd.core.abondance.{AbondanceDbgBus}
import herd.core.salers.{SalersDbgBus}


// ******************************
//             DEBUG
// ******************************
class EstiveDbgBus (p: EstiveParams) extends Bundle {
  val hart = MixedVec(
    for (ph <- p.pHart) yield {
      new HartDbgBus(ph)
    }
  )

  //val aubrac = MixedVec(
  //  for (pa <- p.pAubrac) yield {
  //    new CoreDbgBus(pa)
  //  }
  //)
  //val salers = MixedVec(
  //  for (ps <- p.pSalers) yield {
  //    new CoreDbgBus(ps)
  //  }
  //)
  //val abondance = MixedVec(
  //  for (pa <- p.pAbondance) yield {
  //    new CoreDbgBus(pa)
  //  }
  //)
}           