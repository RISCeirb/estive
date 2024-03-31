/*
 * File: WAESP32SA1V021.scala                                                  *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-03-28 08:35:22 am                                       *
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


class WAESP32SA1V021Sim extends WAESP32SA1V021
                                with BoardSim

object WAESP32SA1V021Sim extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Sim(new WAESP32SA1V021Sim()),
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
