/*
 * File: sbe.cpp
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-01-17 05:29:46 pm
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


#include "sbe.h"


ofstream f_sbe;
int ncommit = 0;

void sbe_init(char *file, bool full) {
  f_sbe.open(file);

  f_sbe << "    N     " << " ";
  f_sbe << "   hart   " << " ";
  f_sbe << "    pc    " << " ";
  f_sbe << "  instr   " << " ";
  f_sbe << "    s1    " << " ";
  f_sbe << "    s2    " << " ";
  f_sbe << "    s3    " << " ";
  f_sbe << "   res    " << " ";
  f_sbe << "  daddr   " << " ";
  if (full) {
    f_sbe << "  tstart  " << " ";
    f_sbe << "   tend   " << " ";
    f_sbe << "  tdiff   " << " ";
  }
  f_sbe << "\n"; 
}

void sbe_write(VEstive *dut, bool full) {
  SBE_NTRACE(NCOMMIT)
}

void sbe_close() {
  f_sbe.close();
}