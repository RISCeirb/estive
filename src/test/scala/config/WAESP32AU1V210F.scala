/*
 * File: WAESP32AU1V210F.scala
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-07-19 02:33:14 pm
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2024 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


package herd.pltf.estive

import chisel3._
import chisel3.util._


class WAESP32AU1V210FSim extends WAESP32AU1V210F
                                with BoardSim

object WAESP32AU1V210FSim extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Sim(new WAESP32AU1V210FSim()),
    firtoolOpts = Array.concat(
      Array(
        "--disable-all-randomization",
        "--strip-debug-info",
        "--split-verilog"
      ),
      args
    )      
  )
}
