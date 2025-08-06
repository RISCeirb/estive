/*
 * File: t4e.cpp
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-08-06 03:04:49 pm
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2025 HerdWare
 * -----                                                                       *
 * Description:                                                                *
 */


#include "t4e.h"

ofstream f_t4e;
int ncommit = 0;

void t4e_init(char *file, bool full) {
  f_t4e.open(file);

  f_t4e << "    N     " << " ";
  f_t4e << "   hart   " << " ";
  f_t4e << "    pc    " << " ";
  f_t4e << "  instr   " << " ";
  f_t4e << "    s1    " << " ";
  f_t4e << "    s2    " << " ";
  f_t4e << "    s3    " << " ";
  f_t4e << "   res    " << " ";
  f_t4e << "  daddr   " << " ";
  if (full) {
    f_t4e << "  tstart  " << " ";
    f_t4e << "   tend   " << " ";
    f_t4e << "  tdiff   " << " ";
  }
  f_t4e << "\n"; 
}

void t4e_write(VSim *dut, bool full) {
  T4E_NTRACE(NCOMMIT)
}

void t4e_close() {
  f_t4e.close();
}