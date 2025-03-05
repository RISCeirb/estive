/*
 * File: sim.h
 * Created Date: 2025-03-05 11:27:48 am
 * Author: Mathieu Escouteloup
 * -----
 * Last Modified: 2025-03-05 11:30:07 am
 * Modified By: Mathieu Escouteloup
 * Email: mathieu.escouteloup@ims-bordeaux.com
 * -----
 * License: See LICENSE.md
 * Copyright (c) 2025 HerdWare
 * -----
 * Description: 
 */

 #ifndef _SIM_
 #define _SIM_ 
 
 #include <stdlib.h>
 #include <stdio.h>
 #include "VSim.h"
 #include "verilated.h"
 #include "verilated_vcd_c.h"
 #include "svdpi.h"
 #include "VSim__Dpi.h"
 #include <time.h>
 
 #include <iostream>
 #include <iomanip>
 #include <fstream>
 using namespace std;
 
 #include "lib/hw.h"
 #include "lib/sbe.h"
 #include "lib/hpc.h"
 
 #define TRIGGER_DELAY 100
 #define RESET_DELAY 50
 
 #define GPIOC_PIN_UART0W  24
 #define GPIOC_PIN_END     31
 
 #define CLK_N             3
 #define CLK_DIV_MAX       5
 #define CLK_MAIN_REDGE    (clk_cnt[clk_main] == clk_div[clk_main])
 #define CLK_EDGE_RISE(n)  (clk_cnt[n] == clk_div[n])   
 #define CLK_EDGE_FALL(n)  (clk_cnt[n] == 0)   
 #define CLK_LEVEL(n)      (!(clk_cnt[n] < clk_div[n])) 
 #define CLK_LEVEL_HIGH(n) (!(clk_cnt[n] < clk_div[n])) 
 #define CLK_LEVEL_LOW(n)  ((clk_cnt[n] < clk_div[n])) 
 #define clk_cycle         (clk_edge >> 1)
 #define CLK_CYCLE(n)      ((clk_edge >> 1)/clk_div[n])
 #define RST_CYCLE         5
 
 #define _CORE_INIT(num, mem) \
 if (use_c##mem[num]) {; \
   svSetScope(svGetScopeFromName("TOP.Sim.m_estive.m_set.m_core_" #num ".m_c" #mem ".m_ram.m_ram")); \
   cout << svGetNameFromScope(svGetScope()) << endl; \
   if (hex_byte) { \
     dut->ext_readmemh_byte(c##mem##file[num]); \
   } else { \
     dut->ext_readmemh_data(c##mem##file[num]); \
   } \
 }
 #define CORE_INIT(num, mem) _CORE_INIT(num, mem)
 
 #define CORE_INIT_0(mem) 
 #define CORE_INIT_1(mem) CORE_INIT_0(mem); CORE_INIT(0, mem)
 #define CORE_INIT_2(mem) CORE_INIT_1(mem); CORE_INIT(1, mem)
 #define CORE_INIT_3(mem) CORE_INIT_2(mem); CORE_INIT(2, mem)
 #define CORE_INIT_4(mem) CORE_INIT_3(mem); CORE_INIT(3, mem)
 
 #define _CORE_INIT_N(num, mem) CORE_INIT_##num(mem)
 #define CORE_INIT_N(num, mem) _CORE_INIT_N(num, mem)
 
 #endif