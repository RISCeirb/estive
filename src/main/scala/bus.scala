/*
 * File: bus.scala                                                             *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-07-08 10:07:20 pm                                       *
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

import herd.common.core.{HartSimBus}


// ******************************
//           SIMULATION
// ******************************
class EstiveSimBus (p: EstiveParams) extends Bundle {
  val hart = MixedVec((0 until p.nHart) map {
    h => new HartSimBus(p.pHart(h))
  })
}           