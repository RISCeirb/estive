/*
 * File: uart.h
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

#ifndef _UART_
#define _UART_ 

#include <stdlib.h>
#include <stdio.h>
#include <iostream>
using namespace std;

#define BIT_IDLE  1
#define BIT_START 0
#define BIT_STOP  1

#define S0_IDLE   0
#define S1_START  1
#define S2_DATA0  2
#define S2_DATA1  3
#define S2_DATA2  4
#define S2_DATA3  5
#define S2_DATA4  6
#define S2_DATA5  7
#define S2_DATA6  8
#define S2_DATA7  9
#define S3_PARITY 10
#define S4_STOP0  11
#define S5_STOP1  12

class VUart
{
public:
    VUart(int cycle);
    char tx_up();
    bool tx_av();
    void tx_write(char data);
    void rx_up(char rx);
    bool rx_av();
    char rx_read();

    void display();

private:
    int cycle;
    int tx_fsm;
    int tx_cnt;
    char tx_valid;
    char tx_data;
    int rx_fsm;
    int rx_cnt;
    char rx_valid;
    char rx_data;
};


#endif