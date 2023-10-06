/*
 * File: WAESP32AU1V021.scala                                                    *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-06-13 05:08:08 pm                                       *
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


class WAESP32AU1V021Sim extends WAESP32AU1V021
                                with BoardSim

object WAESP32AU1V021Sim extends App {
  (new chisel3.stage.ChiselStage).emitVerilog(new EstiveSim(new WAESP32AU1V021Sim()), args)
}