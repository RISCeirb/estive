/*
 * File: HESP32AB1V020.scala                                                    *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-06-13 05:55:57 pm                                       *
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


class HESP32AB1V020Sim extends HESP32AB1V020
                                with BoardSim

object HESP32AB1V020Sim extends App {
  (new chisel3.stage.ChiselStage).emitVerilog(new EstiveSim(new HESP32AB1V020Sim()), args)
}