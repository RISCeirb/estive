/*
 * File: C32CHAB1V020.scala                                                    *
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


package herd.pltf.cheese

import chisel3._
import chisel3.util._


class C32CHAB1V020Sim extends C32CHAB1V020
                                with BoardSim

object C32CHAB1V020Sim extends App {
  (new chisel3.stage.ChiselStage).emitVerilog(new CheeseSim(new C32CHAB1V020Sim()), args)
}