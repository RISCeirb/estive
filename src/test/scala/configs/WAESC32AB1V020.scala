/*
 * File: WAESC32AB1V020.scala                                                    *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-06-14 02:52:35 pm                                       *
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


class WAESC32AB1V020Sim extends WAESC32AB1V020
                                with BoardSim

object WAESC32AB1V020Sim extends App {
  (new chisel3.stage.ChiselStage).emitVerilog(new EstiveSim(new WAESC32AB1V020Sim()), args)
}