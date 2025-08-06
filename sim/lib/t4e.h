/*
 * File: t4e.h
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-08-06 03:05:42 pm
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2025 HerdWare
 * -----                                                                       *
 * Description:                                                                *
 */


#ifndef _T4E_
#define _T4E_ 

#include <stdlib.h>
#include <stdio.h>
#include "VSim.h"

#include <iostream>
#include <iomanip>
#include <fstream>
using namespace std;

#include "hw.h"

#define T4E_TRACE(commit)                                                                     \
if (dut->io_o_t4e_##commit##_done == 1) {                                                     \
  ncommit = ncommit + 1;                                                                      \
  f_t4e << " " << setfill('0') << setw(8) << dec << ncommit << "  ";                          \
  if (NHART > 1) {                                                                            \
    f_t4e << "0x" << setfill('0') << setw(8) << hex << dut->io_o_t4e_##commit##_hart << " ";  \
  } else {                                                                                    \
    f_t4e << "0x00000000" << " ";                                                             \
  }                                                                                           \
  f_t4e << "0x" << setfill('0') << setw(8) << hex << dut->io_o_t4e_##commit##_pc << " ";      \
  f_t4e << "0x" << setfill('0') << setw(8) << hex << dut->io_o_t4e_##commit##_instr << " ";   \
  f_t4e << "0x" << setfill('0') << setw(8) << hex << dut->io_o_t4e_##commit##_s1 << " ";      \
  f_t4e << "0x" << setfill('0') << setw(8) << hex << dut->io_o_t4e_##commit##_s2 << " ";      \
  f_t4e << "0x" << setfill('0') << setw(8) << hex << dut->io_o_t4e_##commit##_s3 << " ";      \
  f_t4e << "0x" << setfill('0') << setw(8) << hex << dut->io_o_t4e_##commit##_res << " ";     \
  f_t4e << "0x" << setfill('0') << setw(8) << hex << dut->io_o_t4e_##commit##_daddr << " ";   \
  if (full) {                                                                                 \
  f_t4e << " " << setfill('0') << setw(8) << dec << dut->io_o_t4e_##commit##_tstart << "  ";  \
  f_t4e << " " << setfill('0') << setw(8) << dec << dut->io_o_t4e_##commit##_tend << "  ";    \
  f_t4e << " " << setfill('0') << setw(8) << dec << dut->io_o_t4e_##commit##_tdiff << "  ";   \
  }                                                                                           \
  f_t4e << "\n";                                                                              \
}  

#define INSERT_NOPS_1   nop; INSERT_NOPS_0
#define T4E_TRACE_1 T4E_TRACE(0)
#define T4E_TRACE_2 T4E_TRACE_1;  T4E_TRACE(1)
#define T4E_TRACE_3 T4E_TRACE_2;  T4E_TRACE(2)
#define T4E_TRACE_4 T4E_TRACE_3;  T4E_TRACE(3)
#define T4E_TRACE_5 T4E_TRACE_4;  T4E_TRACE(4)
#define T4E_TRACE_6 T4E_TRACE_5;  T4E_TRACE(5)
#define T4E_TRACE_7 T4E_TRACE_6;  T4E_TRACE(6)
#define T4E_TRACE_8 T4E_TRACE_7;  T4E_TRACE(7)

#define T4E_NTRACE_(commit) T4E_TRACE_##commit
#define T4E_NTRACE(commit) T4E_NTRACE_(commit)

void t4e_init(char *file, bool full);
void t4e_write(VSim *dut, bool full);
void t4e_close();

#endif