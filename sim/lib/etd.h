/*
 * File: etd.h
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-11-09 11:15:57 am
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


#ifndef _ETD_
#define _ETD_ 

#include <stdlib.h>
#include <stdio.h>
#include "VEstiveSim.h"

#include <iostream>
#include <iomanip>
#include <fstream>
using namespace std;

#include "configs.h"


#define ETD_TRACE(commit)                                                                     \
if (dut->io_o_etd_##commit##_done == 1) {                                                     \
  ncommit = ncommit + 1;                                                                      \
  f_etd << " " << setfill('0') << setw(8) << dec << ncommit << "  ";                          \
  if (NHART > 1) {                                                                            \
    f_etd << "0x" << setfill('0') << setw(8) << hex << dut->io_o_etd_##commit##_hart << " ";  \
  } else {                                                                                    \
    f_etd << "0x00000000" << " ";                                                             \
  }                                                                                           \
  f_etd << "0x" << setfill('0') << setw(8) << hex << dut->io_o_etd_##commit##_pc << " ";      \
  f_etd << "0x" << setfill('0') << setw(8) << hex << dut->io_o_etd_##commit##_instr << " ";   \
  f_etd << "0x" << setfill('0') << setw(8) << hex << dut->io_o_etd_##commit##_s1 << " ";      \
  f_etd << "0x" << setfill('0') << setw(8) << hex << dut->io_o_etd_##commit##_s2 << " ";      \
  f_etd << "0x" << setfill('0') << setw(8) << hex << dut->io_o_etd_##commit##_s3 << " ";      \
  f_etd << "0x" << setfill('0') << setw(8) << hex << dut->io_o_etd_##commit##_res << " ";     \
  f_etd << "0x" << setfill('0') << setw(8) << hex << dut->io_o_etd_##commit##_daddr << " ";   \
  if (full) {                                                                                 \
  f_etd << " " << setfill('0') << setw(8) << dec << dut->io_o_etd_##commit##_tstart << "  ";  \
  f_etd << " " << setfill('0') << setw(8) << dec << dut->io_o_etd_##commit##_tend << "  ";    \
  f_etd << " " << setfill('0') << setw(8) << dec << dut->io_o_etd_##commit##_tdiff << "  ";   \
  }                                                                                           \
  f_etd << "\n";                                                                              \
}  

#define INSERT_NOPS_1   nop; INSERT_NOPS_0
#define ETD_TRACE_1 ETD_TRACE(0)
#define ETD_TRACE_2 ETD_TRACE_1;  ETD_TRACE(1)
#define ETD_TRACE_3 ETD_TRACE_2;  ETD_TRACE(2)
#define ETD_TRACE_4 ETD_TRACE_3;  ETD_TRACE(3)
#define ETD_TRACE_5 ETD_TRACE_4;  ETD_TRACE(4)
#define ETD_TRACE_6 ETD_TRACE_5;  ETD_TRACE(5)
#define ETD_TRACE_7 ETD_TRACE_6;  ETD_TRACE(6)
#define ETD_TRACE_8 ETD_TRACE_7;  ETD_TRACE(7)

#define ETD_NTRACE_(commit) ETD_TRACE_##commit
#define ETD_NTRACE(commit) ETD_NTRACE_(commit)


void etd_init_trace(char *file, bool full);
void etd_write_trace(VEstiveSim *dut, bool full);
void etd_close_trace();

#endif