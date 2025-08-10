/*
 * File: sim.cpp
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2025-08-06 03:06:51 pm
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2025 HerdWare
 * -----                                                                       *
 * Description:                                                                *
 */


#include "sim.h"

int clk_edge = 0;      
int clk_div[CLK_N] = {
  1,
  2,
  5
};

int clk_cnt[CLK_N] = {
  0,
  0,
  0
};
int clk_main = 1;   

ofstream f_log;
ofstream f_csv;

int main(int argc, char **argv) {
  // ******************************
  //           ARGUMENTS
  // ******************************
  char* bootfile;         // .hex format
  char* promfile;         // .hex format
  char* pramfile;         // .hex format
  char* cromfile[NCORE];  // .hex format
  char* cramfile[NCORE];  // .hex format
  char* vcdfile;          // .vcd format
  char* uartfile;         // .hex format
  char* logfile;          // .yaml format
  char* t4efile;          // .t4e format
  char* csvfile;          // .csv format
  char* exec_name;        // string

  int nuartcycle = 5;
  int ntrigger = 0;
  int nreset = 0;
  int ninstr = 0;
  int nvcdstart = 0;

  string mode = "exec";
  bool has_name = false;
  bool use_boot = false;
  bool use_prom = false;
  bool use_pram = false;
  bool use_crom[NCORE] = {false};
  bool use_cram[NCORE] = {false};
  bool use_vcd = false;
  bool use_log = false;
  bool use_trigger = false;
  bool use_ninstr = false;
  bool use_reset = false;
  bool use_uart_in = false;
  bool use_uart_out = false;
  bool use_t4e = false;
  bool use_hpc = false;
  bool use_mem_scope = false;
  bool hex_byte = true;
  bool t4e_full = true;

  for (int a = 1; a < argc; a = a + 1) {
    string cmd = argv[a];
    char* val = argv[a + 1];

    if (cmd == "--hex-data") {
      hex_byte = false;
    }
    if (cmd == "--boot") {
      use_boot = true;
      bootfile = val;
      a = a + 1;
    }
    if (cmd == "--prom") {
      use_prom = true;
      promfile = val;
      a = a + 1;
    }
    if (cmd == "--pram") {
      use_pram = true;
      pramfile = val;
      a = a + 1;
    }
    if (cmd == "--crom") {
      int num = atoi(val);
      use_crom[num] = true;
      cromfile[num] = argv[a + 2];
      a = a + 2;
    }
    if (cmd == "--cram") {
      int num = atoi(val);
      use_cram[num] = true;
      cramfile[num] = argv[a + 2];
      a = a + 2;
    }
    if (cmd == "--name") {
      has_name = true;
      exec_name = val;
      a = a + 1;
    }
    if (cmd == "--mode") {
      string sval = val;
      if (sval == "test") {
        mode = "test";
      }
      if (sval == "csv") {
        mode = "csv";
      }
      a = a + 1;
    }
    if (cmd == "--ntrigger") {
      use_trigger = true;
      ntrigger = atoi(val);
      if (ntrigger == 0) {
        use_trigger = false;
      }
      a = a + 1;
    }
    if (cmd == "--ninstr") {
      use_ninstr = true;
      ninstr = atoi(val);
      if (ninstr == 0) {
        use_ninstr = false;
      }
      a = a + 1;
    }
    if (cmd == "--nreset") {
      use_reset = true;
      nreset = atoi(val);
      a = a + 1;
    }
    if (cmd == "--uart-in") {
      use_uart_in = true;
      uartfile = val;
      a = a + 1;
    }
    if (cmd == "--uart-cycle") {
      nuartcycle = atoi(val);
      a = a + 1;
    }
    if (cmd == "--uart-out") {
      use_uart_out = true;
    }
    if (cmd == "--vcd") {
      use_vcd = true;
      vcdfile = val;
      a = a + 1;
    }
    if (cmd == "--vcd-start") {
      nvcdstart = atoi(val);
      a = a + 1;
    }
    if (cmd == "--log") {
      use_log = true;
      logfile = val;
      a = a + 1;
    }
    if (cmd == "--t4e") {
      use_t4e = true;
      t4efile = val;
      a = a + 1;
    }
    if (cmd == "--t4e-isa") {
      t4e_full = false;
    }
    if (cmd == "--hpc") {
      use_hpc = true;
    }
    if (cmd == "--csv") {
      csvfile = val;
      a = a + 1;
    }
    if (cmd == "--clk-main") {
      if (atoi(val) < CLK_N) {
        clk_main = atoi(val);
      }
      a = a + 1;
    }
    if (cmd == "--mem-scope") {
      use_mem_scope = true;
    }
  }

  // ******************************
  //    SIMULATION CONFIGURATION
  // ******************************
  time_t test_time = time(NULL);

	// Initialize Verilators variables
	Verilated::commandArgs(argc, argv);

  // Create an instance of our module under test
	VSim *dut = new VSim;

  // Generate VCD
  Verilated::traceEverOn(true);
  VerilatedVcdC* dut_trace = new VerilatedVcdC;
  dut->trace(dut_trace, 99);
  if (use_vcd) {
    dut_trace->open(vcdfile);
  }

	// Test variables
  bool end = false;   // Test end
  bool swend = false;   // Test end
  int d32 = 0;
  int result = -1;    // SW result
  int cycle = 0;      // Cycles
  int instret = 0;    // Retired instructions  
  
  // ******************************
  //           INITIATION
  // ******************************
  if (use_t4e) {
    t4e_init(t4efile, t4e_full);
  }

  // ------------------------------
  //            MEMORY
  // ------------------------------
  // Memory scopes
  if (use_mem_scope) {
    Verilated::scopesDump();
  }

  // Platform BOOT
  if (use_boot) {
    // Call task to initialize memory
    svSetScope(svGetScopeFromName("TOP.Sim.m_estive.m_boot.m_ram.m_ram"));

    if (hex_byte) {
      dut->ext_readmemh_byte(bootfile);
    } else {
      dut->ext_readmemh_data(bootfile);
    }
  }
  
  // Platform ROM
  if (use_prom) {
    // Call task to initialize memory
    svSetScope(svGetScopeFromName("TOP.Sim.m_estive.m_prom.m_ram.m_ram"));

    if (hex_byte) {
      dut->ext_readmemh_byte(promfile);
    } else {
      dut->ext_readmemh_data(promfile);
    }
  }
  
  // Platform RAM
  if (use_pram) {
    // Call task to initialize memory
    svSetScope(svGetScopeFromName("TOP.Sim.m_estive.m_pram.m_ram.m_ram"));

    if (hex_byte) {
      dut->ext_readmemh_byte(pramfile);
    } else {
      dut->ext_readmemh_data(pramfile);
    }
  }

  // Core ROM/RAM
  CORE_INIT_N(NCORE, rom)
  CORE_INIT_N(NCORE, ram)

  // ------------------------------
  //             UART
  // ------------------------------
  dut->io_i_host_uart_config_0_en = 1;
  dut->io_i_host_uart_config_0_d8 = 1;
  dut->io_i_host_uart_config_0_parity = 1;
  dut->io_i_host_uart_config_0_stop = 1;
  dut->io_i_host_uart_config_0_cycle = nuartcycle;

  dut->io_b_host_uart_port_0_rx_0_ready = 1;

  ifstream f_uart;   

  f_uart.open(uartfile);

  if (use_uart_in && f_uart.fail()) { 
    cout << "\033[1;31m";
    cout << "Error: UART file does not exist." << endl; 
    cout << "\033[0m";
    return 1;
  }

  // ------------------------------
  //             MODE
  // ------------------------------
  if (mode == "csv") {
    f_csv.open(csvfile);
  }

  // ******************************
  //         DEFAULT SIGNALS
  // ******************************
  dut->io_b_d32_0_out_ready = 1;

  // ******************************
  //           RESET LOOP
  // ****************************** 
  while (CLK_CYCLE(clk_main) < RST_CYCLE) {
    // ------------------------------
    //         CLOCK & RESET
    // ------------------------------ 
    dut->reset = 1;
    dut->clock = CLK_LEVEL(clk_main);
    dut->io_i_clk_0 = CLK_LEVEL(0);
    dut->io_i_clk_1 = CLK_LEVEL(1);  
    dut->io_i_clk_2 = CLK_LEVEL(2);  
    
    // ------------------------------
    //             UPDATE
    // ------------------------------ 
  	dut->eval();
    if (use_vcd && (CLK_CYCLE(clk_main) >= nvcdstart)) {
      dut_trace->dump(clk_edge);
    }   
    
    clk_edge = clk_edge + 1; 
    for (int c = 0; c < CLK_N; c = c + 1) {
      if (clk_cnt[c] == (clk_div[c] * 2) - 1) {
        clk_cnt[c] = 0;
      } else {
        clk_cnt[c] = clk_cnt[c] + 1;
      }
    }
  }

  // ******************************
  //           MAIN LOOP
  // ****************************** 
	while ((!Verilated::gotFinish()) && (end == false)) {
    // ------------------------------
    //         CLOCK & RESET
    // ------------------------------ 
    dut->reset = 0;
    if (use_reset) {
      if ((CLK_CYCLE(clk_main) >= nreset) && (CLK_CYCLE(clk_main) < (nreset + RST_CYCLE))) {
        dut->reset = 1;
      }
    }

    dut->clock = CLK_LEVEL(clk_main);
    dut->io_i_clk_0 = CLK_LEVEL(0);
    dut->io_i_clk_1 = CLK_LEVEL(1);  
    dut->io_i_clk_2 = CLK_LEVEL(2); 

    // ------------------------------
    //              T4E
    // ------------------------------ 
    if (CLK_EDGE_FALL(clk_main)) {
      if (use_t4e) {
        t4e_write(dut, t4e_full);
      }
    }

    // ------------------------------
    //              UART
    // ------------------------------
    if (CLK_EDGE_RISE(clk_main)) {
      // ..............................
      //             WRITE
      // ..............................
      if (use_uart_in) {    
        dut->io_b_host_uart_port_0_tx_0_valid = 0;

        if (dut->io_o_host_uart_status_0_tx_idle && dut->io_b_host_uart_port_0_tx_0_ready && (dut->io_b_gpio32_2_out & (1 << GPIOC_PIN_UART0W))) {
          string uart_swbyte;
          uint8_t uart_wbyte;

          f_uart >> uart_swbyte;

          if (!f_uart.eof()) {
            uart_wbyte = stoul(uart_swbyte, nullptr, 16);
            dut->io_b_host_uart_port_0_tx_0_valid = 1;
            dut->io_b_host_uart_port_0_tx_0_data = uart_wbyte;
          }
        }
      }

      // ..............................
      //             READ
      // ..............................
      if (use_uart_out) {    
        if (dut->io_b_host_uart_port_0_rx_0_valid) {
          cout << dut->io_b_host_uart_port_0_rx_0_data;
        }
      }
    }

    // ------------------------------
    //             MODE
    // ------------------------------
    if (CLK_EDGE_RISE(clk_main)) {
      if (mode == "test") {
        if (dut->io_b_d32_0_out_valid) {
          switch (d32) {
            case 0:
              result = dut->io_b_d32_0_out_data;
              break;
            case 1:
              cycle = dut->io_b_d32_0_out_data;
              break;
            case 2:
              instret = dut->io_b_d32_0_out_data;
              break;
          }
          d32 = d32 + 1;
        }
      } else if (mode == "csv") {
        if (dut->io_b_d32_0_out_valid) {
          f_csv << dut->io_b_d32_0_out_data << ", ";
        }
      }
    }

    // ------------------------------
    //             END
    // ------------------------------
    // SW Trigger
    if (dut->io_b_gpio32_2_out & (1 << GPIOC_PIN_END)) {
      end = true;
      swend = true;
    }

    // Test trigger
    if ((CLK_CYCLE(clk_main) > (ntrigger + TRIGGER_DELAY)) && (ntrigger > 0)) {
      end = true;
    }    
    
    // ------------------------------
    //             UPDATE
    // ------------------------------ 
  	dut->eval();
    if (use_vcd && (CLK_CYCLE(clk_main) >= nvcdstart)) {
      dut_trace->dump(clk_edge);
    }   
    
    clk_edge = clk_edge + 1; 
    for (int c = 0; c < CLK_N; c = c + 1) {
      if (clk_cnt[c] == (clk_div[c] * 2) - 1) {
        clk_cnt[c] = 0;
      } else {
        clk_cnt[c] = clk_cnt[c] + 1;
      }
    }
  } 

  // ******************************
  //             REPORT
  // ******************************
  bool check_result = true;
  bool check_ninstr = true;
  bool check_trigger = true;

  if (mode == "test") {
    check_result = (result == 0);
    check_ninstr = !use_ninstr || (instret >= ninstr);
    check_trigger = !use_trigger || (cycle == ntrigger);
  }

  // ------------------------------
  //            DISPLAY
  // ------------------------------
  if (has_name) {
    cout << "\033[1;34m";
    cout << "EXEC NAME: " << exec_name; 
    cout << "\033[0m" << endl; 
  }
  if (mode == "test") {
    if (check_result && check_trigger && check_ninstr) {
      cout << "\033[1;32m";
      cout << "TEST REPORT: SUCCESS.";
      cout << "\033[0m" << endl;
    } else if (check_result) {
      cout << "\033[1;33m";
      cout << "TEST REPORT: WRONG INFOS.";
      cout << "\033[0m" << endl;
    } else if (swend || !use_trigger || ((clk_edge) < ((ntrigger + TRIGGER_DELAY) * 2))) {
      cout << "\033[1;31m";
      cout << "TEST REPORT: FAILED.";
      cout << "\033[0m" << endl;
    } else {
      cout << "\033[1;31m";
      cout << "TEST REPORT: TIMEOUT.";
      cout << "\033[0m" << endl;
    } 
    if (!check_trigger) {
      cout << "Expected cycles: " << ntrigger << endl;
      cout << "Real cycles: " << cycle << endl;  
    }
    if (!check_ninstr) {
      cout << "Expected instructions: " << ninstr << endl;
      cout << "Real instructions: " << instret << endl;
    }
  }  

  if (use_vcd) {
    cout << "VCD file: " << vcdfile << endl;
  }
  if (use_t4e) {
    cout << "T4E file: " << t4efile << endl;
  } 
//  cout << "Simulation fast clock cycles (/" << clk_div[0] << "): " << CLK_CYCLE(0) << endl;  
//  cout << "Simulation main clock cycles (/" << clk_div[clk_main] << "): " << CLK_CYCLE(clk_main) << endl;  
  cout << "Main clock cycles: " << CLK_CYCLE(clk_main) << endl;  

  // ------------------------------
  //              LOG
  // ------------------------------
  if (use_log) {
    f_log.open(logfile, ofstream::app);

    if (has_name) {
      f_log << "- name: \"" << exec_name << "\"" << endl;
    } else {
      f_log << "- name: \"simulation\"" << endl;
    }
    if (check_result && check_trigger && check_ninstr) {
      f_log << "  status: \"SUCCESS\"" << endl;
    } else if (check_result) {
      f_log << "  status: \"WRONG INFO\"" << endl;
    } else if (use_trigger && ((clk_edge) >= ((ntrigger + TRIGGER_DELAY) * 2))) {
      f_log << "  status: \"TIMEOUT\"" << endl;
    } else {
      f_log << "  status: \"FAILED\"" << endl;
    }
    if (!check_trigger) {
      f_log << "  cycle_exp: " << ntrigger << endl;
    }
    f_log << "  cycle_real: " << cycle << endl;  
    if (!check_ninstr) {
      f_log << "  instr_exp: " << ninstr << endl;
    }
    f_log << "  instr_real: " << instret << endl;
    if (use_boot) {
      f_log << "  file_boot: \"" << bootfile << "\""  << endl;
    }
    if (use_prom) {
      f_log << "  file_prom: \"" << promfile << "\""  << endl;
    }
    if (use_pram) {
      f_log << "  file_pram: \"" << pramfile << "\""  << endl;
    }
    for (int c = 0; c < NCORE; c = c + 1) {
      if (use_crom[c]) {
        f_log << "  file_crom_" << c << ": \"" << cromfile[c] << "\""  << endl;
      }
      if (use_cram[c]) {
        f_log << "  file_cram_" << c << ": \"" << cramfile[c] << "\""  << endl;
      }
    }
    if (use_vcd) {
      f_log << "  file_vcd: \"" << vcdfile << "\""  << endl;
    }
    if (use_t4e) {
      f_log << "  file_t4e: \"" << t4efile << "\""  << endl;
    }
    f_log << "  clk_fast_div: " << clk_div[0] << endl; 
    f_log << "  clk_main_div: " << clk_div[clk_main] << endl; 
    f_log << "  clk_fast_cycle: " << CLK_CYCLE(0) << endl; 
    f_log << "  clk_main_cycle: " << CLK_CYCLE(clk_main) << endl; 

    if (use_hpc) {
      HPC_LOG_N(NHART)
    }

    f_log.close();
  }

  // ------------------------------
  //             HPC
  // ------------------------------
  if (use_hpc) {
    HPC_DISPLAY_N(NHART)
  }

  // ******************************
  //             CLOSE
  // ******************************
  if (use_t4e) {
    t4e_close();
  }
  if (mode == "csv") {
    f_csv.close();
  }

  dut_trace->close();
  exit(EXIT_SUCCESS);
}
