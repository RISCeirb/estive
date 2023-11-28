/*
 * File: uart.cpp
 * Created Date: 2023-11-28 13:27:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-11-09 11:15:57 am
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */

#include "uart.h"

VUart::VUart(int cycle) {
  this->cycle = cycle;
  this->tx_fsm = S0_IDLE;
  this->tx_cnt = 0;
  this->tx_valid = 0;
  this->rx_fsm = S0_IDLE;
  this->rx_cnt = 0;
  this->rx_valid = 0;
}

char VUart::tx_up() {
  char tx_bit = BIT_IDLE;

  if (this->tx_fsm == S0_IDLE) {
    if (this->tx_valid) {
      this->tx_fsm = S1_START;
      this->tx_cnt = 0;
    }
  } else {
    switch (this->tx_fsm) {
      case S1_START:
        tx_bit = BIT_START;
        if (this->tx_cnt == (this->cycle - 1)) {
          this->tx_fsm = S2_DATA0;
          this->tx_cnt = 0;
        } else {
          this->tx_cnt = this->tx_cnt + 1;
        }
        break;
      case S2_DATA0:
        tx_bit = (tx_data >> 0) & 1;
        if (this->tx_cnt == (this->cycle - 1)) {
          this->tx_fsm = S2_DATA1;
          this->tx_cnt = 0;
        } else {
          this->tx_cnt = this->tx_cnt + 1;
        }
        break;
      case S2_DATA1:
        tx_bit = (tx_data >> 1) & 1;
        if (this->tx_cnt == (this->cycle - 1)) {
          this->tx_fsm = S2_DATA2;
          this->tx_cnt = 0;
        } else {
          this->tx_cnt = this->tx_cnt + 1;
        }
        break;
      case S2_DATA2:
        tx_bit = (tx_data >> 2) & 1;
        if (this->tx_cnt == (this->cycle - 1)) {
          this->tx_fsm = S2_DATA3;
          this->tx_cnt = 0;
        } else {
          this->tx_cnt = this->tx_cnt + 1;
        }
        break;
      case S2_DATA3:
        tx_bit = (tx_data >> 3) & 1;
        if (this->tx_cnt == (this->cycle - 1)) {
          this->tx_fsm = S2_DATA4;
          this->tx_cnt = 0;
        } else {
          this->tx_cnt = this->tx_cnt + 1;
        }
        break;
      case S2_DATA4:
        tx_bit = (tx_data >> 4) & 1;
        if (this->tx_cnt == (this->cycle - 1)) {
          this->tx_fsm = S2_DATA5;
          this->tx_cnt = 0;
        } else {
          this->tx_cnt = this->tx_cnt + 1;
        }
        break;
      case S2_DATA5:
        tx_bit = (tx_data >> 5) & 1;
        if (this->tx_cnt == (this->cycle - 1)) {
          this->tx_fsm = S2_DATA6;
          this->tx_cnt = 0;
        } else {
          this->tx_cnt = this->tx_cnt + 1;
        }
        break;
      case S2_DATA6:
        tx_bit = (tx_data >> 6) & 1;
        if (this->tx_cnt == (this->cycle - 1)) {
          this->tx_fsm = S2_DATA7;
          this->tx_cnt = 0;
        } else {
          this->tx_cnt = this->tx_cnt + 1;
        }
        break;
      case S2_DATA7:
        tx_bit = (tx_data >> 7) & 1;
        if (this->tx_cnt == (this->cycle - 1)) {
          this->tx_fsm = S3_PARITY;
          this->tx_cnt = 0;
        } else {
          this->tx_cnt = this->tx_cnt + 1;
        }
        break;
      case S3_PARITY:
        tx_bit = 0;
        for (int b = 0; b < 8; b = b + 1) {
          tx_bit = tx_bit ^ ((tx_data >> b) & 1);
        }
        if (this->tx_cnt == (this->cycle - 1)) {
          this->tx_fsm = S4_STOP0;
          this->tx_cnt = 0;
        } else {
          this->tx_cnt = this->tx_cnt + 1;
        }
        break;
      case S4_STOP0:
        tx_bit = BIT_STOP;
        if (this->tx_cnt == (this->cycle - 1)) {
          this->tx_fsm = S0_IDLE;
          this->tx_cnt = 0;
          this->tx_valid = false;
        } else {
          this->tx_cnt = this->tx_cnt + 1;
        }
        break;
      default:
        tx_bit = BIT_IDLE;
        this->tx_fsm = S0_IDLE;
        break;
    }
  }
  return tx_bit;
}

bool VUart::tx_av() {
  return !this->tx_valid;
}

void VUart::tx_write(char data) {
  if (!this->tx_valid) {
    this->tx_valid = true;
    this->tx_data = data;
  }
}

void VUart::rx_up(char rx) {
  if (this->rx_fsm == S0_IDLE) {
    if (rx == BIT_START) {
      this->rx_fsm = S1_START;
      this->rx_cnt = 0;
    }
  } else {
    switch (this->rx_fsm) {
      case S1_START:
        if (this->rx_cnt == (this->cycle >> 1)) {
          this->rx_fsm = S2_DATA0;
          this->rx_cnt = 0;
          this->rx_valid = 0;
          this->rx_data = 0;
        } else {
          this->rx_cnt = this->rx_cnt + 1;
        }
        break;
      case S2_DATA0:
        if (this->rx_cnt == (this->cycle - 1)) {
          this->rx_fsm = S2_DATA1;
          this->rx_cnt = 0;
          this->rx_data = this->rx_data | ((rx & 1) << 0);
        } else {
          this->rx_cnt = this->rx_cnt + 1;
        }
        break;
      case S2_DATA1:
        if (this->rx_cnt == (this->cycle - 1)) {
          this->rx_fsm = S2_DATA2;
          this->rx_cnt = 0;
          this->rx_data = this->rx_data | ((rx & 1) << 1);
        } else {
          this->rx_cnt = this->rx_cnt + 1;
        }
        break;
      case S2_DATA2:
        if (this->rx_cnt == (this->cycle - 1)) {
          this->rx_fsm = S2_DATA3;
          this->rx_cnt = 0;
          this->rx_data = this->rx_data | ((rx & 1) << 2);
        } else {
          this->rx_cnt = this->rx_cnt + 1;
        }
        break;
      case S2_DATA3:
        if (this->rx_cnt == (this->cycle - 1)) {
          this->rx_fsm = S2_DATA4;
          this->rx_cnt = 0;
          this->rx_data = this->rx_data | ((rx & 1) << 3);
        } else {
          this->rx_cnt = this->rx_cnt + 1;
        }
        break;
      case S2_DATA4:
        if (this->rx_cnt == (this->cycle - 1)) {
          this->rx_fsm = S2_DATA5;
          this->rx_cnt = 0;
          this->rx_data = this->rx_data | ((rx & 1) << 4);
        } else {
          this->rx_cnt = this->rx_cnt + 1;
        }
        break;
      case S2_DATA5:
        if (this->rx_cnt == (this->cycle - 1)) {
          this->rx_fsm = S2_DATA6;
          this->rx_cnt = 0;
          this->rx_data = this->rx_data | ((rx & 1) << 5);
        } else {
          this->rx_cnt = this->rx_cnt + 1;
        }
        break;
      case S2_DATA6:
        if (this->rx_cnt == (this->cycle - 1)) {
          this->rx_fsm = S2_DATA7;
          this->rx_cnt = 0;
          this->rx_data = this->rx_data | ((rx & 1) << 6);
        } else {
          this->rx_cnt = this->rx_cnt + 1;
        }
        break;
      case S2_DATA7:
        if (this->rx_cnt == (this->cycle - 1)) {
          this->rx_fsm = S3_PARITY;
          this->rx_cnt = 0;
          this->rx_data = this->rx_data | ((rx & 1) << 7);
        } else {
          this->rx_cnt = this->rx_cnt + 1;
        }
        break;
      case S3_PARITY:
        if (this->rx_cnt == (this->cycle - 1)) {
          this->rx_fsm = S4_STOP0;
          this->rx_cnt = 0;
        } else {
          this->rx_cnt = this->rx_cnt + 1;
        }
        break;
      case S4_STOP0:
        if (this->rx_cnt == (this->cycle - 1)) {
          this->rx_fsm = S0_IDLE;
          this->rx_cnt = 0;
          this->rx_valid = true;
        } else {
          this->rx_cnt = this->rx_cnt + 1;
        }
        break;
      default:
        this->rx_fsm = S0_IDLE;
        break;
    }
  }
}

bool VUart::rx_av() {
  return this->tx_valid;

}

char VUart::rx_read() {
  this->rx_valid = 0;
  return this->rx_valid;
}

void VUart::display() {
  cout << "VUART: " << endl;
  cout << "cycle: " << this->cycle << endl;
  cout << "tx fsm: " << this->tx_fsm << endl;
  cout << "tx cnt: " << this->tx_cnt << endl;
  cout << "tx valid: " << ((int) this->tx_valid) << endl;
  cout << "tx data: " << ((int) this->tx_data) << endl;
  cout << "rx fsm: " << this->rx_fsm << endl;
  cout << "rx cnt: " << this->rx_cnt << endl;
  cout << "rx valid: " << ((int) this->rx_valid) << endl;
  cout << "rx data: " << ((int) this->rx_data) << endl;
}
