/*
 * File: WAESP32SA1V030S1.scala                                                *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-11-20 01:34:47 pm                                       *
 * Modified By: Mathieu Escouteloup                                            *
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2024 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


package herd.pltf.estive

import chisel3._
import chisel3.util._


class WAESP32SA1V030S1Sim extends WAESP32SA1V030S1
                                with BoardSim

object WAESP32SA1V030S1Sim extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Sim(new WAESP32SA1V030S1Sim()),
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
