/*
 * File: WAESP32BE1V000.scala                                                  *
 * Created Date: 2024-03-28 07:46:20 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-12-04 09:35:12 am                                       *
 * Modified By: Mathieu Escouteloup                                            *
 * Email: mathieu.escouteloup@ims-bordeaux.com                                 *
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2024 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


package herd.pltf.estive

import chisel3._
import chisel3.util._


class WAESP32BE1V000Sim extends WAESP32BE1V000
                                with BoardSim

object WAESP32BE1V000Sim extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Sim(new WAESP32BE1V000Sim()),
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
