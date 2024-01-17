/*
 * File: bus.scala                                                             *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-01-17 04:20:57 pm                                       *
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

import herd.common.core.{HartSimBus}
import herd.core.aubrac.{AubracSimBus}
import herd.core.abondance.{AbondanceSimBus}
import herd.core.salers.{SalersSimBus}


// ******************************
//           SIMULATION
// ******************************
class EstiveSimBus (p: EstiveParams) extends Bundle {
  val hart = MixedVec(
    for (ph <- p.pHart) yield {
      new HartSimBus(ph)
    }
  )
}           