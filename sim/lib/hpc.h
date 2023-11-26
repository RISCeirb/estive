/*
 * File: hpc.h
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-11-14 06:48:35 pm
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


#ifndef _HPC_
#define _HPC_ 

#include <stdlib.h>
#include <stdio.h>
#include "VEstiveSim.h"

#include "configs.h"


#define HPC_DISPLAY(core, num) \
cout << "------------------------------" << endl; \
cout << "CORE: " #core " " #num "" << endl; \
cout << "------------------------------" << endl; \
cout << "Cycles: " << dut->io_o_dbg_##core##_##num##_hpc_cycle << endl; \
cout << "Time: " << dut->io_o_dbg_##core##_##num##_hpc_time << endl; \
cout << "Retired instructions: " << dut->io_o_dbg_##core##_##num##_hpc_instret << endl; \
cout << "ALU instructions: " << dut->io_o_dbg_##core##_##num##_hpc_alu << endl; \
cout << "BRU instructions: " << dut->io_o_dbg_##core##_##num##_hpc_bru << endl; \
cout << "MUL instructions: " << dut->io_o_dbg_##core##_##num##_hpc_mul << endl; \
cout << "DIV instructions: " << dut->io_o_dbg_##core##_##num##_hpc_div << endl; \
cout << "Load instructions: " << dut->io_o_dbg_##core##_##num##_hpc_ld << endl; \
cout << "Store instructions: " << dut->io_o_dbg_##core##_##num##_hpc_st << endl; \
cout << "BR instructions: " << dut->io_o_dbg_##core##_##num##_hpc_br << endl; \
cout << "BR forward instructions: " << dut->io_o_dbg_##core##_##num##_hpc_brfor << endl; \
cout << "BR backward instructions: " << dut->io_o_dbg_##core##_##num##_hpc_brback << endl; \
cout << "JAL instructions: " << dut->io_o_dbg_##core##_##num##_hpc_jal << endl; \
cout << "JALR instructions: " << dut->io_o_dbg_##core##_##num##_hpc_jalr << endl; \
cout << "CALL instructions: " << dut->io_o_dbg_##core##_##num##_hpc_call << endl; \
cout << "RET instructions: " << dut->io_o_dbg_##core##_##num##_hpc_ret << endl; \
cout << "Read cycle instructions: " << dut->io_o_dbg_##core##_##num##_hpc_rdcycle << endl; \
cout << "Cache flush instructions: " << dut->io_o_dbg_##core##_##num##_hpc_cflush << endl; \
cout << "16-bit instructions: " << dut->io_o_dbg_##core##_##num##_hpc_i16 << endl; \
cout << "32-bit instructions: " << dut->io_o_dbg_##core##_##num##_hpc_i32 << endl; \
cout << "0 read port: " << dut->io_o_dbg_##core##_##num##_hpc_rport0 << endl; \
cout << "1 read port: " << dut->io_o_dbg_##core##_##num##_hpc_rport1 << endl; \
cout << "2 read port: " << dut->io_o_dbg_##core##_##num##_hpc_rport2 << endl; \
cout << "Taken BR: " << dut->io_o_dbg_##core##_##num##_hpc_brtaken << endl; \
cout << "Taken BR forward: " << dut->io_o_dbg_##core##_##num##_hpc_brfortaken << endl; \
cout << "Taken BR backward: " << dut->io_o_dbg_##core##_##num##_hpc_brbacktaken << endl; \
cout << "Not taken BR: " << dut->io_o_dbg_##core##_##num##_hpc_brnot << endl; \
cout << "Not taken BR forward: " << dut->io_o_dbg_##core##_##num##_hpc_brfornot << endl; \
cout << "Not taken BR backward: " << dut->io_o_dbg_##core##_##num##_hpc_brbacknot << endl; \
cout << "Mispredicted instructions: " << dut->io_o_dbg_##core##_##num##_hpc_mispred << endl; \
cout << "Mispredicted BR: " << dut->io_o_dbg_##core##_##num##_hpc_misbr << endl; \
cout << "Mispredicted BR taken: " << dut->io_o_dbg_##core##_##num##_hpc_misbrtaken << endl; \
cout << "Mispredicted BR forward taken: " << dut->io_o_dbg_##core##_##num##_hpc_misbrfortaken << endl; \
cout << "Mispredicted BR backward taken: " << dut->io_o_dbg_##core##_##num##_hpc_misbrbacktaken << endl; \
cout << "Mispredicted BR not taken: " << dut->io_o_dbg_##core##_##num##_hpc_misbrnot << endl; \
cout << "Mispredicted BR forward not taken: " << dut->io_o_dbg_##core##_##num##_hpc_misbrfornot << endl; \
cout << "Mispredicted BR backward not taken: " << dut->io_o_dbg_##core##_##num##_hpc_misbrbacknot << endl; \
cout << "Mispredicted JALR: " << dut->io_o_dbg_##core##_##num##_hpc_misjalr << endl; \
cout << "Mispredicted CALL: " << dut->io_o_dbg_##core##_##num##_hpc_miscall << endl; \
cout << "Mispredicted RET: " << dut->io_o_dbg_##core##_##num##_hpc_misret << endl; \
cout << "Partial instructions: " << dut->io_o_dbg_##core##_##num##_hpc_ipart << endl; \
cout << "Instruction buffer full: " << dut->io_o_dbg_##core##_##num##_hpc_ifull << endl; \
cout << "Instruction buffer dead: " << dut->io_o_dbg_##core##_##num##_hpc_idead << endl; \
cout << "Wait source dependency: " << dut->io_o_dbg_##core##_##num##_hpc_waitsrc << endl; \
cout << "Wait MUL unit: " << dut->io_o_dbg_##core##_##num##_hpc_waitmul << endl; \
cout << "Wait DIV unit: " << dut->io_o_dbg_##core##_##num##_hpc_waitdiv << endl; \
cout << "Wait data request: " << dut->io_o_dbg_##core##_##num##_hpc_waitdreq << endl; \
cout << "Wait data acknowledgement: " << dut->io_o_dbg_##core##_##num##_hpc_waitdack << endl; \
cout << "Empty buffer for misaligned instructions: " << dut->io_o_dbg_##core##_##num##_hpc_eimisalign << endl; \
cout << "Empty fetch port: " << dut->io_o_dbg_##core##_##num##_hpc_efetch << endl; \
cout << "Empty commit port: " << dut->io_o_dbg_##core##_##num##_hpc_ecommit << endl; \
cout << "L1I hits: " << dut->io_o_dbg_##core##_##num##_hpc_l1ihit << endl; \
cout << "L1I misses: " << dut->io_o_dbg_##core##_##num##_hpc_l1imiss << endl; \
cout << "L1I prefetches: " << dut->io_o_dbg_##core##_##num##_hpc_l1ipftch << endl; \
cout << "L1D hits: " << dut->io_o_dbg_##core##_##num##_hpc_l1dhit << endl; \
cout << "L1D misses: " << dut->io_o_dbg_##core##_##num##_hpc_l1dmiss << endl; \
cout << "L1D prefetches: " << dut->io_o_dbg_##core##_##num##_hpc_l1dpftch << endl; \
cout << "L2 hits: " << dut->io_o_dbg_##core##_##num##_hpc_l2hit << endl; \
cout << "L2 misses: " << dut->io_o_dbg_##core##_##num##_hpc_l2miss << endl; \
cout << "L2 prefetches: " << dut->io_o_dbg_##core##_##num##_hpc_l2pftch << endl; \
cout << "------------------------------" << endl; \
cout << endl;

#define HPC_DISPLAY_0(core)
#define HPC_DISPLAY_1(core) HPC_DISPLAY(core, 0)
#define HPC_DISPLAY_2(core) HPC_DISPLAY_0(core); HPC_DISPLAY(core, 1)
#define HPC_DISPLAY_3(core) HPC_DISPLAY_1(core); HPC_DISPLAY(core, 2)
#define HPC_DISPLAY_4(core) HPC_DISPLAY_2(core); HPC_DISPLAY(core, 3)

#define HPC_DISPLAY_N_(core,num) HPC_DISPLAY_##num(core)
#define HPC_DISPLAY_N(core,num) HPC_DISPLAY_N_(core,num)

#endif