/*
 * File: sbe.h
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-01-17 05:29:12 pm
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


#ifndef _SBE_
#define _SBE_ 

#include <stdlib.h>
#include <stdio.h>
#include "VEstive.h"

#include <iostream>
#include <iomanip>
#include <fstream>
using namespace std;

#include "configs.h"


#define SBE_TRACE(commit)                                                                     \
if (dut->io_o_sbe_##commit##_done == 1) {                                                     \
  ncommit = ncommit + 1;                                                                      \
  f_sbe << " " << setfill('0') << setw(8) << dec << ncommit << "  ";                          \
  if (NHART > 1) {                                                                            \
    f_sbe << "0x" << setfill('0') << setw(8) << hex << dut->io_o_sbe_##commit##_hart << " ";  \
  } else {                                                                                    \
    f_sbe << "0x00000000" << " ";                                                             \
  }                                                                                           \
  f_sbe << "0x" << setfill('0') << setw(8) << hex << dut->io_o_sbe_##commit##_pc << " ";      \
  f_sbe << "0x" << setfill('0') << setw(8) << hex << dut->io_o_sbe_##commit##_instr << " ";   \
  f_sbe << "0x" << setfill('0') << setw(8) << hex << dut->io_o_sbe_##commit##_s1 << " ";      \
  f_sbe << "0x" << setfill('0') << setw(8) << hex << dut->io_o_sbe_##commit##_s2 << " ";      \
  f_sbe << "0x" << setfill('0') << setw(8) << hex << dut->io_o_sbe_##commit##_s3 << " ";      \
  f_sbe << "0x" << setfill('0') << setw(8) << hex << dut->io_o_sbe_##commit##_res << " ";     \
  f_sbe << "0x" << setfill('0') << setw(8) << hex << dut->io_o_sbe_##commit##_daddr << " ";   \
  if (full) {                                                                                 \
  f_sbe << " " << setfill('0') << setw(8) << dec << dut->io_o_sbe_##commit##_tstart << "  ";  \
  f_sbe << " " << setfill('0') << setw(8) << dec << dut->io_o_sbe_##commit##_tend << "  ";    \
  f_sbe << " " << setfill('0') << setw(8) << dec << dut->io_o_sbe_##commit##_tdiff << "  ";   \
  }                                                                                           \
  f_sbe << "\n";                                                                              \
}  

#define INSERT_NOPS_1   nop; INSERT_NOPS_0
#define SBE_TRACE_1 SBE_TRACE(0)
#define SBE_TRACE_2 SBE_TRACE_1;  SBE_TRACE(1)
#define SBE_TRACE_3 SBE_TRACE_2;  SBE_TRACE(2)
#define SBE_TRACE_4 SBE_TRACE_3;  SBE_TRACE(3)
#define SBE_TRACE_5 SBE_TRACE_4;  SBE_TRACE(4)
#define SBE_TRACE_6 SBE_TRACE_5;  SBE_TRACE(5)
#define SBE_TRACE_7 SBE_TRACE_6;  SBE_TRACE(6)
#define SBE_TRACE_8 SBE_TRACE_7;  SBE_TRACE(7)

#define SBE_NTRACE_(commit) SBE_TRACE_##commit
#define SBE_NTRACE(commit) SBE_NTRACE_(commit)


void sbe_init(char *file, bool full);
void sbe_write(VEstive *dut, bool full);
void sbe_close();

#endif