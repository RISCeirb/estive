/*
 * File: WAESP32SA1V021.scala                                                  *
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-11-03 04:29:14 pm                                       *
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


class WAESP32SA1V021Sim extends WAESP32SA1V021
                                with BoardSim

object WAESP32SA1V021Sim extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new EstiveSim(new WAESP32SA1V021Sim()),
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