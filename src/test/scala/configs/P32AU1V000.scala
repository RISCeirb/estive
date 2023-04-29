/*
 * File: P32AU1V000.scala                                                      *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-04-12 05:03:11 pm                                       *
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


object CheeseSimP32AU1V000 extends App {
  (new chisel3.stage.ChiselStage).emitVerilog(new CheeseSim(new CheeseConfigP32AU1V000(
    debug = true,
    nBootByte = "00040000",
    niRomByte = "00040000",
    niRamByte = "00040000"
  )), args)
}