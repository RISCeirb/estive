/*
 * File: WAESP32AU1V010S1.scala                                                *
 * Created Date: 2024-03-28 07:46:20 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-06-25 02:17:52 pm                                       *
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


class WAESP32AU1V010S1Sim extends WAESP32AU1V010S1
                                with BoardSim

object WAESP32AU1V010S1Sim extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new Sim(new WAESP32AU1V010S1Sim()),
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
