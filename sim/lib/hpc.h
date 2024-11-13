/*
 * File: hpc.h
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-11-05 05:48:09 pm
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2024 HerdWare
 * -----                                                                       *
 * Description:                                                                *
 */


#ifndef _HPC_
#define _HPC_ 

#include <stdlib.h>
#include <stdio.h>
#include "VSim.h"

#include "hw.h"


#define HPC_DISPLAY(num) \
cout << "------------------------------" << endl; \
cout << "           HART: " #num "" << endl; \
cout << "------------------------------" << endl; \
cout << "Cycles: " << dut->io_o_sim_hart_##num##_hpc_cycle << endl; \
cout << "Time: " << dut->io_o_sim_hart_##num##_hpc_time << endl; \
cout << "Retired instructions: " << dut->io_o_sim_hart_##num##_hpc_instret << endl; \
cout << "ALU instructions: " << dut->io_o_sim_hart_##num##_hpc_alu << endl; \
cout << "BRU instructions: " << dut->io_o_sim_hart_##num##_hpc_bru << endl; \
cout << "MUL instructions: " << dut->io_o_sim_hart_##num##_hpc_mul << endl; \
cout << "DIV instructions: " << dut->io_o_sim_hart_##num##_hpc_div << endl; \
cout << "Load instructions: " << dut->io_o_sim_hart_##num##_hpc_ld << endl; \
cout << "Store instructions: " << dut->io_o_sim_hart_##num##_hpc_st << endl; \
cout << "BR instructions: " << dut->io_o_sim_hart_##num##_hpc_br << endl; \
cout << "BR forward instructions: " << dut->io_o_sim_hart_##num##_hpc_brfor << endl; \
cout << "BR backward instructions: " << dut->io_o_sim_hart_##num##_hpc_brback << endl; \
cout << "JAL instructions: " << dut->io_o_sim_hart_##num##_hpc_jal << endl; \
cout << "JALR instructions: " << dut->io_o_sim_hart_##num##_hpc_jalr << endl; \
cout << "CALL instructions: " << dut->io_o_sim_hart_##num##_hpc_call << endl; \
cout << "RET instructions: " << dut->io_o_sim_hart_##num##_hpc_ret << endl; \
cout << "Read cycle instructions: " << dut->io_o_sim_hart_##num##_hpc_rdcycle << endl; \
cout << "Cache flush instructions: " << dut->io_o_sim_hart_##num##_hpc_cflush << endl; \
cout << "16-bit instructions: " << dut->io_o_sim_hart_##num##_hpc_i16 << endl; \
cout << "32-bit instructions: " << dut->io_o_sim_hart_##num##_hpc_i32 << endl; \
cout << "0 read port: " << dut->io_o_sim_hart_##num##_hpc_rport0 << endl; \
cout << "1 read port: " << dut->io_o_sim_hart_##num##_hpc_rport1 << endl; \
cout << "2 read port: " << dut->io_o_sim_hart_##num##_hpc_rport2 << endl; \
cout << "Taken BR: " << dut->io_o_sim_hart_##num##_hpc_brtaken << endl; \
cout << "Taken BR forward: " << dut->io_o_sim_hart_##num##_hpc_brfortaken << endl; \
cout << "Taken BR backward: " << dut->io_o_sim_hart_##num##_hpc_brbacktaken << endl; \
cout << "Not taken BR: " << dut->io_o_sim_hart_##num##_hpc_brnot << endl; \
cout << "Not taken BR forward: " << dut->io_o_sim_hart_##num##_hpc_brfornot << endl; \
cout << "Not taken BR backward: " << dut->io_o_sim_hart_##num##_hpc_brbacknot << endl; \
cout << "Mispredicted instructions: " << dut->io_o_sim_hart_##num##_hpc_mispred << endl; \
cout << "Mispredicted BR: " << dut->io_o_sim_hart_##num##_hpc_misbr << endl; \
cout << "Mispredicted BR taken: " << dut->io_o_sim_hart_##num##_hpc_misbrtaken << endl; \
cout << "Mispredicted BR forward taken: " << dut->io_o_sim_hart_##num##_hpc_misbrfortaken << endl; \
cout << "Mispredicted BR backward taken: " << dut->io_o_sim_hart_##num##_hpc_misbrbacktaken << endl; \
cout << "Mispredicted BR not taken: " << dut->io_o_sim_hart_##num##_hpc_misbrnot << endl; \
cout << "Mispredicted BR forward not taken: " << dut->io_o_sim_hart_##num##_hpc_misbrfornot << endl; \
cout << "Mispredicted BR backward not taken: " << dut->io_o_sim_hart_##num##_hpc_misbrbacknot << endl; \
cout << "Mispredicted JALR: " << dut->io_o_sim_hart_##num##_hpc_misjalr << endl; \
cout << "Mispredicted CALL: " << dut->io_o_sim_hart_##num##_hpc_miscall << endl; \
cout << "Mispredicted RET: " << dut->io_o_sim_hart_##num##_hpc_misret << endl; \
cout << "Partial instructions: " << dut->io_o_sim_hart_##num##_hpc_ipart << endl; \
cout << "Instruction buffer full: " << dut->io_o_sim_hart_##num##_hpc_ifull << endl; \
cout << "Instruction buffer dead: " << dut->io_o_sim_hart_##num##_hpc_idead << endl; \
cout << "Wait source dependency: " << dut->io_o_sim_hart_##num##_hpc_waitsrc << endl; \
cout << "Wait MUL unit: " << dut->io_o_sim_hart_##num##_hpc_waitmul << endl; \
cout << "Wait DIV unit: " << dut->io_o_sim_hart_##num##_hpc_waitdiv << endl; \
cout << "Wait data request: " << dut->io_o_sim_hart_##num##_hpc_waitdreq << endl; \
cout << "Wait data acknowledgement: " << dut->io_o_sim_hart_##num##_hpc_waitdack << endl; \
cout << "Empty buffer for misaligned instructions: " << dut->io_o_sim_hart_##num##_hpc_eimisalign << endl; \
cout << "Empty fetch port: " << dut->io_o_sim_hart_##num##_hpc_efetch << endl; \
cout << "Empty commit port: " << dut->io_o_sim_hart_##num##_hpc_ecommit << endl; \
cout << "L1I hits: " << dut->io_o_sim_hart_##num##_hpc_l1ihit << endl; \
cout << "L1I misses: " << dut->io_o_sim_hart_##num##_hpc_l1imiss << endl; \
cout << "L1I prefetches: " << dut->io_o_sim_hart_##num##_hpc_l1ipftch << endl; \
cout << "L1D hits: " << dut->io_o_sim_hart_##num##_hpc_l1dhit << endl; \
cout << "L1D misses: " << dut->io_o_sim_hart_##num##_hpc_l1dmiss << endl; \
cout << "L1D prefetches: " << dut->io_o_sim_hart_##num##_hpc_l1dpftch << endl; \
cout << "L2 hits: " << dut->io_o_sim_hart_##num##_hpc_l2hit << endl; \
cout << "L2 misses: " << dut->io_o_sim_hart_##num##_hpc_l2miss << endl; \
cout << "L2 prefetches: " << dut->io_o_sim_hart_##num##_hpc_l2pftch << endl; \
cout << "------------------------------" << endl; \
cout << endl;

#define HPC_DISPLAY_0
#define HPC_DISPLAY_1 HPC_DISPLAY(0)
#define HPC_DISPLAY_2 HPC_DISPLAY_0; HPC_DISPLAY(1)
#define HPC_DISPLAY_3 HPC_DISPLAY_1; HPC_DISPLAY(2)
#define HPC_DISPLAY_4 HPC_DISPLAY_2; HPC_DISPLAY(3)

#define HPC_DISPLAY_N_(num) HPC_DISPLAY_##num
#define HPC_DISPLAY_N(num) HPC_DISPLAY_N_(num)

#define HPC_LOG(num) \
f_log << "  hpc:" << endl; \
f_log << "    hart_" << num << ":" << endl; \
f_log << "      cycle: " << dut->io_o_sim_hart_##num##_hpc_cycle << endl; \
f_log << "      time: " << dut->io_o_sim_hart_##num##_hpc_time << endl; \
f_log << "      instret: " << dut->io_o_sim_hart_##num##_hpc_instret << endl; \
f_log << "      alu: " << dut->io_o_sim_hart_##num##_hpc_alu << endl; \
f_log << "      bru: " << dut->io_o_sim_hart_##num##_hpc_bru << endl; \
f_log << "      mul: " << dut->io_o_sim_hart_##num##_hpc_mul << endl; \
f_log << "      div: " << dut->io_o_sim_hart_##num##_hpc_div << endl; \
f_log << "      ld: " << dut->io_o_sim_hart_##num##_hpc_ld << endl; \
f_log << "      st: " << dut->io_o_sim_hart_##num##_hpc_st << endl; \
f_log << "      br: " << dut->io_o_sim_hart_##num##_hpc_br << endl; \
f_log << "      brfor: " << dut->io_o_sim_hart_##num##_hpc_brfor << endl; \
f_log << "      brback: " << dut->io_o_sim_hart_##num##_hpc_brback << endl; \
f_log << "      jal: " << dut->io_o_sim_hart_##num##_hpc_jal << endl; \
f_log << "      jalr: " << dut->io_o_sim_hart_##num##_hpc_jalr << endl; \
f_log << "      call: " << dut->io_o_sim_hart_##num##_hpc_call << endl; \
f_log << "      ret: " << dut->io_o_sim_hart_##num##_hpc_ret << endl; \
f_log << "      rdcycle: " << dut->io_o_sim_hart_##num##_hpc_rdcycle << endl; \
f_log << "      cflush: " << dut->io_o_sim_hart_##num##_hpc_cflush << endl; \
f_log << "      i16: " << dut->io_o_sim_hart_##num##_hpc_i16 << endl; \
f_log << "      i32: " << dut->io_o_sim_hart_##num##_hpc_i32 << endl; \
f_log << "      rport0: " << dut->io_o_sim_hart_##num##_hpc_rport0 << endl; \
f_log << "      rport1: " << dut->io_o_sim_hart_##num##_hpc_rport1 << endl; \
f_log << "      rport2: " << dut->io_o_sim_hart_##num##_hpc_rport2 << endl; \
f_log << "      brtaken: " << dut->io_o_sim_hart_##num##_hpc_brtaken << endl; \
f_log << "      brfortaken: " << dut->io_o_sim_hart_##num##_hpc_brfortaken << endl; \
f_log << "      brbacktaken: " << dut->io_o_sim_hart_##num##_hpc_brbacktaken << endl; \
f_log << "      brnot: " << dut->io_o_sim_hart_##num##_hpc_brnot << endl; \
f_log << "      brfornot: " << dut->io_o_sim_hart_##num##_hpc_brfornot << endl; \
f_log << "      brbacknot: " << dut->io_o_sim_hart_##num##_hpc_brbacknot << endl; \
f_log << "      mispred: " << dut->io_o_sim_hart_##num##_hpc_mispred << endl; \
f_log << "      misbr: " << dut->io_o_sim_hart_##num##_hpc_misbr << endl; \
f_log << "      misbrtaken: " << dut->io_o_sim_hart_##num##_hpc_misbrtaken << endl; \
f_log << "      misbrfortaken: " << dut->io_o_sim_hart_##num##_hpc_misbrfortaken << endl; \
f_log << "      misbrbacktaken: " << dut->io_o_sim_hart_##num##_hpc_misbrbacktaken << endl; \
f_log << "      misbrnot: " << dut->io_o_sim_hart_##num##_hpc_misbrnot << endl; \
f_log << "      misbrfornot: " << dut->io_o_sim_hart_##num##_hpc_misbrfornot << endl; \
f_log << "      misbrbacknot: " << dut->io_o_sim_hart_##num##_hpc_misbrbacknot << endl; \
f_log << "      misjalr: " << dut->io_o_sim_hart_##num##_hpc_misjalr << endl; \
f_log << "      miscall: " << dut->io_o_sim_hart_##num##_hpc_miscall << endl; \
f_log << "      misret: " << dut->io_o_sim_hart_##num##_hpc_misret << endl; \
f_log << "      ipart: " << dut->io_o_sim_hart_##num##_hpc_ipart << endl; \
f_log << "      ifull: " << dut->io_o_sim_hart_##num##_hpc_ifull << endl; \
f_log << "      idead: " << dut->io_o_sim_hart_##num##_hpc_idead << endl; \
f_log << "      waitsrc: " << dut->io_o_sim_hart_##num##_hpc_waitsrc << endl; \
f_log << "      waitmul: " << dut->io_o_sim_hart_##num##_hpc_waitmul << endl; \
f_log << "      waitdiv: " << dut->io_o_sim_hart_##num##_hpc_waitdiv << endl; \
f_log << "      waitdreq: " << dut->io_o_sim_hart_##num##_hpc_waitdreq << endl; \
f_log << "      waitdack: " << dut->io_o_sim_hart_##num##_hpc_waitdack << endl; \
f_log << "      eimisalign: " << dut->io_o_sim_hart_##num##_hpc_eimisalign << endl; \
f_log << "      efetch: " << dut->io_o_sim_hart_##num##_hpc_efetch << endl; \
f_log << "      ecommit: " << dut->io_o_sim_hart_##num##_hpc_ecommit << endl; \
f_log << "      l1ihit: " << dut->io_o_sim_hart_##num##_hpc_l1ihit << endl; \
f_log << "      l1imiss: " << dut->io_o_sim_hart_##num##_hpc_l1imiss << endl; \
f_log << "      l1ipftch: " << dut->io_o_sim_hart_##num##_hpc_l1ipftch << endl; \
f_log << "      l1dhit: " << dut->io_o_sim_hart_##num##_hpc_l1dhit << endl; \
f_log << "      l1dmiss: " << dut->io_o_sim_hart_##num##_hpc_l1dmiss << endl; \
f_log << "      l1dpftch: " << dut->io_o_sim_hart_##num##_hpc_l1dpftch << endl; \
f_log << "      l2hit: " << dut->io_o_sim_hart_##num##_hpc_l2hit << endl; \
f_log << "      l2miss: " << dut->io_o_sim_hart_##num##_hpc_l2miss << endl; \
f_log << "      l2pftch: " << dut->io_o_sim_hart_##num##_hpc_l2pftch << endl; \

#define HPC_LOG_0
#define HPC_LOG_1 HPC_LOG(0)
#define HPC_LOG_2 HPC_LOG_0; HPC_LOG(1)
#define HPC_LOG_3 HPC_LOG_1; HPC_LOG(2)
#define HPC_LOG_4 HPC_LOG_2; HPC_LOG(3)

#define HPC_LOG_N_(num) HPC_LOG_##num
#define HPC_LOG_N(num) HPC_LOG_N_(num)

#endif