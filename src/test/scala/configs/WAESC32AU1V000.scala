/*
 * File: WAESC32AU1V000.scala                                                    *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-06-14 02:52:32 pm                                       *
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


class WAESC32AU1V000Sim extends WAESC32AU1V000
                                with BoardSim

object WAESC32AU1V000Sim extends App {
  (new chisel3.stage.ChiselStage).emitVerilog(new EstiveSim(new WAESC32AU1V000Sim()), args)
}