/*
 * File: sim.cpp
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-11-08 07:19:36 pm
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


#include <stdlib.h>
#include <stdio.h>
#include "VEstiveSim.h"
#include "verilated.h"
#include "verilated_vcd_c.h"
#include "svdpi.h"
#include "VEstiveSim__Dpi.h"
#include <time.h>

#include <iostream>
#include <iomanip>
#include <fstream>
using namespace std;

#include "lib/configs.h"
#include "lib/etd.h"
#include "lib/hpc.h"

#define TRIGGER_DELAY 100
#define RESET_DELAY 50

#define GPIOC_PIN_UARTW   27
#define GPIOC_PIN_END     31

ofstream f_csv;

int main(int argc, char **argv) {
  // ******************************
  //           ARGUMENTS
  // ******************************
  char* bootfile;   // .hex format
  char* iromfile;   // .hex format
  char* vcdfile;    // .vcd format
  char* uartfile;   // .hex format
  char* etdfile;    // .etd format
  char* csvfile;    // .csv format
  char* exec_name;  // string

  int nuartcycle = 5;
  int ntrigger = 0;
  int nreset = 0;
  int ninst = 0;

  string mode = "exec";
  bool use_irom = false;
  bool use_vcd = false;
  bool use_trigger = false;
  bool use_ninst = false;
  bool use_reset = false;
  bool use_uart_in = false;
  bool use_uart_out = false;
  bool use_etd = false;
  bool use_hpc = false;
  bool hex_byte = true;
  bool etd_full = true;

  for (int a = 1; a < argc; a++) {
    string cmd = argv[a];
    char* val = argv[a + 1];

    if (cmd == "--hex-data") {
      hex_byte = false;
    }
    if (cmd == "--boot") {
      bootfile = val;
      a++;
    }
    if (cmd == "--irom") {
      use_irom = true;
      iromfile = val;
      a++;
    }
    if (cmd == "--name") {
      exec_name = val;
      a++;
    }
    if (cmd == "--mode") {
      string sval = val;
      if (sval == "test") {
        mode = "test";
      }
      if (sval == "csv") {
        mode = "csv";
      }
      a++;
    }
    if (cmd == "--ntrigger") {
      use_trigger = true;
      ntrigger = atoi(val);
      if (ntrigger == 0) {
        use_trigger = false;
      }
      a++;
    }
    if (cmd == "--ninst") {
      use_ninst = true;
      ninst = atoi(val);
      if (ninst == 0) {
        use_ninst = false;
      }
      a++;
    }
    if (cmd == "--nreset") {
      use_reset = true;
      nreset = atoi(val);
      a++;
    }
    if (cmd == "--uart-in") {
      use_uart_in = true;
      uartfile = val;
      a++;
    }
    if (cmd == "--uart-cycle") {
      nuartcycle = atoi(val);
      a++;
    }
    if (cmd == "--uart-out") {
      use_uart_out = true;
    }
    if (cmd == "--vcd") {
      use_vcd = true;
      vcdfile = val;
      a++;
    }
    if (cmd == "--etd") {
      use_etd = true;
      etdfile = val;
      a++;
    }
    if (cmd == "--etd-isa") {
      etd_full = false;
    }
    if (cmd == "--hpc") {
      use_hpc = true;
    }
    if (cmd == "--csv") {
      csvfile = val;
      a++;
    }
  }

  // ******************************
  //    SIMULATION CONFIGURATION
  // ******************************
  time_t test_time = time(NULL);

	// Initialize Verilators variables
	Verilated::commandArgs(argc, argv);

  // Create an instance of our module under test
	VEstiveSim *dut = new VEstiveSim;

  // Generate VCD
  Verilated::traceEverOn(true);
  VerilatedVcdC* dut_trace = new VerilatedVcdC;
  dut->trace(dut_trace, 99);
  if (use_vcd) {
    dut_trace->open(vcdfile);
  }

	// Test variables
  int clock = 0;      // Clock cycle since start
  bool end = false;   // Test end
  int d32 = 0;
  int result = -1;    // SW result
  int cycle = 0;      // Cycles
  int instret = 0;    // Retired instructions

  if (use_etd) {
    etd_init_trace(etdfile, etd_full);
  }
  if (mode == "csv") {
    f_csv.open(csvfile);
  }
  
  // ******************************
  //           INITIATION
  // ******************************
  // ------------------------------
  //            MEMORY
  // ------------------------------
  // BOOT
  // Call task to initialize memory
  svSetScope(svGetScopeFromName("TOP.EstiveSim.m_estive.m_boot.m_ram.m_ram"));
  // Verilated::scopesDump();
  if (hex_byte) {
    dut->ext_readmemh_byte(bootfile);
  } else {
    dut->ext_readmemh_data(bootfile);
  }
  

  // iROM
  if (use_irom) {
    // Call task to initialize memory
    svSetScope(svGetScopeFromName("TOP.EstiveSim.m_estive.m_irom.m_ram.m_ram"));
    // Verilated::scopesDump();
    if (hex_byte) {
      dut->ext_readmemh_byte(iromfile);
    } else {
      dut->ext_readmemh_data(iromfile);
    }
  }

  // ------------------------------
  //             UART
  // ------------------------------
  dut->io_i_host_uart_config_0_en = 1;
  dut->io_i_host_uart_config_0_is8bit = 1;
  dut->io_i_host_uart_config_0_parity = 1;
  dut->io_i_host_uart_config_0_stop = 1;
  dut->io_i_host_uart_config_0_cycle = 50;

  dut->io_b_host_uart_port_0_rx_0_ready = 1;

  if (use_uart_in || use_uart_out) {
    dut->io_i_host_uart_config_0_cycle = nuartcycle;
  }

  ifstream f_uart;   

  f_uart.open(uartfile);

  if (use_uart_in && f_uart.fail()) { 
    cout << "\033[1;31m";
    cout << "Error: UART file does not exist." << endl; 
    cout << "\033[0m";
    return 1;
  }

  // ******************************
  //         DEFAULT SIGNALS
  // ******************************
  dut->io_b_d32_0_out_ready = 1;

  // ******************************
  //             RESET
  // ******************************
  for (int i = 0; i < 5; i++) {
		dut->clock = 0;
    dut->reset = 1;
		dut->eval();
    if (use_vcd) {
      dut_trace->dump(clock * 10);
    }  

    dut->clock = 1;
  	dut->eval();
    if (use_vcd) {
      dut_trace->dump(clock * 10 + 5);
    }
    clock = clock + 1;
  }
  dut->reset = 0;

  // ******************************
  //           TEST LOOP
  // ******************************
	while ((!Verilated::gotFinish()) && (end == false)) {
    test_time = time(NULL);
    // ------------------------------
    //          FALLING EDGE
    // ------------------------------
		dut->clock = 0;
		dut->eval();
    if (use_vcd) {
      dut_trace->dump(clock * 10);
    }   

    if (use_etd) {
      etd_write_trace(dut, etd_full);
    }      

    // ------------------------------
    //          RISING EDGE
    // ------------------------------
		dut->clock = 1;
		dut->eval();
    if (use_vcd) {
      dut_trace->dump(clock * 10 + 5);
    }   

    // ------------------------------
    //             RESET
    // ------------------------------
    if (use_reset && (clock > nreset) && (clock < (nreset + RESET_DELAY))) {
      dut->reset = 1;
    } else {
      dut->reset = 0;
    }

    // ------------------------------
    //             GPIO
    // ------------------------------
    // if (clock > 25000) {
    //   dut->io_b_gpio_0_in |= 0x00000010;
    // }
    // if (clock > 75000) {
    //   dut->io_b_gpio_0_in &= ~0x00000010;
    // }

    // ------------------------------
    //             UART
    // ------------------------------
    // ..............................
    //             WRITE
    // ..............................
    if (use_uart_in) {    
      dut->io_b_host_uart_port_0_tx_0_valid = 0;
      
      if (dut->io_o_host_uart_status_0_idle && dut->io_b_host_uart_port_0_tx_0_ready && (dut->io_b_gpio_2_out & (1 << GPIOC_PIN_UARTW))) {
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
    // ------------------------------
    //             MODE
    // ------------------------------
    if (mode == "test") {
      if (dut->io_b_d32_0_out_valid) {
        switch (d32) {
          case 0: result = dut->io_b_d32_0_out_bits;
          case 1: cycle = dut->io_b_d32_0_out_bits;
          case 2: instret = dut->io_b_d32_0_out_bits;
        }
        d32 = d32 + 1;
      }
    } else if (mode == "csv") {
      if (dut->io_b_d32_0_out_valid) {
        f_csv << dut->io_b_d32_0_out_bits << ", ";
      }
    }

    // ------------------------------
    //             END
    // ------------------------------
    // SW Trigger
    if (dut->io_b_gpio_2_out & (1 << GPIOC_PIN_END)) {
      end = true;
    }

    // Test trigger
    if (clock > (ntrigger + TRIGGER_DELAY) && (ntrigger > 0)) {
      end = true;
    }

    clock = clock + 1;
	}

  // ******************************
  //             REPORT
  // ******************************
  bool check_result = true;
  bool check_ninst = true;
  bool check_trigger = true;

  // ------------------------------
  //              TEST
  // ------------------------------
  if (mode == "test") {
    check_result = (result == 0);
    check_ninst = !use_ninst || ((instret >= ninst) && (instret < ninst + NCORECOMMIT));
    check_trigger = !use_trigger || (cycle == ntrigger);

    cout << "EXEC NAME: " << exec_name << endl;
    if (check_result && check_trigger && check_ninst) {
      cout << "\033[1;32m";
      cout << "TEST REPORT: SUCCESS." << endl;
      cout << "\033[0m";
    } else if (check_result) {
      cout << "\033[1;33m";
      cout << "TEST REPORT: WRONG INFOS." << endl;
      cout << "\033[0m";
    } else if (use_trigger && (clock >= (ntrigger + TRIGGER_DELAY))) {
      cout << "\033[1;31m";
      cout << "TEST REPORT: TIMEOUT." << endl;
      cout << "\033[0m";
    } else {
      cout << "\033[1;31m";
      cout << "TEST REPORT: FAILED." << endl;
      cout << "\033[0m";
    }    

    if (!check_ninst) {
      cout << "Expected instructions: " << ninst << endl;
    }
    cout << "Retired instructions: " << instret << endl;
    if (!check_trigger) {
      cout << "Expected cycles: " << ntrigger << endl;
    }
    cout << "Real cycles: " << cycle << endl;   
  // ------------------------------
  //              SIM
  // ------------------------------
  } else {
    //cout << "\033[1;37m";
    //cout << "\033[0m";    
  }

  // ------------------------------
  //            COMMON
  // ------------------------------
  //cout << "\033[1;37m";
  cout << "BOOT file: " << bootfile << endl;
  if (use_irom) {
    cout << "iROM file: " << iromfile << endl;
  }
  if (use_vcd) {
    cout << "VCD file: " << vcdfile << endl;
  }
  if (use_etd) {
    cout << "ETD file: " << etdfile << endl;
  }
  cout << "Simulation clock cycles: " << clock << endl;  
  //cout << "\033[0m"; 
  cout << endl;

  // ------------------------------
  //             HPC
  // ------------------------------
  if (use_hpc) {
    HPC_DISPLAY_N(aubrac, CORE_AUBRAC)
    HPC_DISPLAY_N(salers, CORE_SALERS)
    HPC_DISPLAY_N(abondance, CORE_ABONDANCE)
  }

  // ******************************
  //             CLOSE
  // ******************************
  if (use_etd) {
    etd_close_trace();
  }
  if (mode == "csv") {
    f_csv.close();
  }

  dut_trace->close();
  exit(EXIT_SUCCESS);
}
