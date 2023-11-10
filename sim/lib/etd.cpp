/*
 * File: etd.cpp
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-11-09 11:15:47 am
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


#include "etd.h"


ofstream f_etd;
int ncommit = 0;

void etd_init_trace(char *file, bool full) {
  f_etd.open(file);

  f_etd << "    N     " << " ";
  f_etd << "   hart   " << " ";
  f_etd << "    pc    " << " ";
  f_etd << "  instr   " << " ";
  f_etd << "    s1    " << " ";
  f_etd << "    s2    " << " ";
  f_etd << "    s3    " << " ";
  f_etd << "   res    " << " ";
  f_etd << "  daddr   " << " ";
  if (full) {
    f_etd << "  tstart  " << " ";
    f_etd << "   tend   " << " ";
    f_etd << "  tdiff   " << " ";
  }
  f_etd << "\n"; 
}

void etd_write_trace(VEstiveSim *dut, bool full) {
  ETD_NTRACE(NCOMMIT)
}

void etd_close_trace() {
  f_etd.close();
}