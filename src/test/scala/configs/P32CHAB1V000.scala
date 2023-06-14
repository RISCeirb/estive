/*
 * File: P32CHAB1V000.scala                                                    *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-06-13 05:55:54 pm                                       *
 * Modified By: Mathieu Escouteloup                                            *
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


package herd.pltf.cheese

import chisel3._
import chisel3.util._


class P32CHAB1V000Sim extends P32CHAB1V000
                                with BoardSim

object P32CHAB1V000Sim extends App {
  (new chisel3.stage.ChiselStage).emitVerilog(new CheeseSim(new P32CHAB1V000Sim()), args)
}