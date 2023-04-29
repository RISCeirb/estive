/*
 * File: mem.scala
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-04-29 08:12:50 am
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


package herd.pltf.cheese

import chisel3._
import chisel3.util._


trait MemMap0 extends MemMapParams {
  def nDebugAddrBase: String  = "00000000"
  def pcBoot: String          = "00001000"
  def nBootAddrBase: String   = "00000000"
  def nRomAddrBase: String    = "04000000"
  def nRamAddrBase: String    = "08000000"
  def nIOCoreAddrBase: String = "10000000"
  def nIOPltfAddrBase: String = "18000000"
  def nAxi4AddrBase: String   = "80000000"
}