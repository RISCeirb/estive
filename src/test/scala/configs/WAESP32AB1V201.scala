/*
 * File: WAESP32AB1V201.scala
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-10-20 11:20:35 am
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


package herd.pltf.estive

import chisel3._
import chisel3.util._


class WAESP32AB1V201Sim extends WAESP32AB1V201
                                with BoardSim

object WAESP32AB1V201Sim extends App {
  _root_.circt.stage.ChiselStage.emitSystemVerilog(
    new EstiveSim(new WAESP32AB1V201Sim()),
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