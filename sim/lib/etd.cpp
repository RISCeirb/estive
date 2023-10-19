/*
 * File: etd.cpp
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-10-19 07:48:42 am
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


#include "etd.h"


ofstream f_etd;

void etd_init_trace(char *file) {
  f_etd.open(file);

  f_etd << "  hart  " << " ";
  f_etd << "   pc   " << " ";
  f_etd << " instr  " << " ";
  f_etd << " tstart " << " ";
  f_etd << "  tend  " << " ";
  f_etd << " daddr  " << " ";
  f_etd << "\n"; 
}

void etd_write_trace(VEstiveSim *dut) {
  ETD_NTRACE(NCOMMIT)
}

void etd_close_trace() {
  f_etd.close();
}