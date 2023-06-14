/*
 * File: configs.h
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-06-13 05:13:17 pm
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2023 HerdWare                                                 *
 * -----                                                                       *
 * Description:                                                                *
 */


#ifndef CONFIG_H
#define CONFIG_H

// ******************************
//       CORE CONFIGURATION
// ******************************
// ------------------------------
//       CONFIG P32CHAU1V000
// ------------------------------
#ifdef CONFIG_P32CHAU1V000
  #define CORE_MAIN aubrac
  #define CORE_AUBRAC 1
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NDATABIT 32
  #define NCOMMIT 1
  #define NCORECOMMIT 1
// ------------------------------
//       CONFIG C32CHAU1V000
// ------------------------------
#elif CONFIG_C32CHAU1V000
  #define CORE_MAIN aubrac
  #define CORE_AUBRAC 1
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NDATABIT 32
  #define NCOMMIT 1
  #define NCORECOMMIT 1
// ------------------------------
//       CONFIG P32CHAU1V020
// ------------------------------
#elif CONFIG_P32CHAU1V020
  #define CORE_MAIN aubrac
  #define CORE_AUBRAC 1
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NDATABIT 32
  #define NCOMMIT 1
  #define NCORECOMMIT 1
// ------------------------------
//       CONFIG C32CHAU1V020
// ------------------------------
#elif CONFIG_C32CHAU1V020
  #define CORE_MAIN aubrac
  #define CORE_AUBRAC 1
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NDATABIT 32
  #define NCOMMIT 1
  #define NCORECOMMIT 1
// ------------------------------
//       CONFIG P32CHAU1V021
// ------------------------------
#elif CONFIG_P32CHAU1V021
  #define CORE_MAIN aubrac
  #define CORE_AUBRAC 1
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NDATABIT 32
  #define NCOMMIT 1
  #define NCORECOMMIT 1
// ------------------------------
//       CONFIG P32CHSA1V000
// ------------------------------
#elif CONFIG_P32CHSA1V000
  #define CORE_MAIN salers
  #define CORE_AUBRAC 0
  #define CORE_SALERS 1
  #define CORE_ABONDANCE 0
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//       CONFIG P32CHAB1V000
// ------------------------------
#elif CONFIG_P32CHAB1V000
  #define CORE_MAIN abondance
  #define CORE_AUBRAC 0
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 1
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//       CONFIG C32CHAB1V000
// ------------------------------
#elif CONFIG_C32CHAB1V000
  #define CORE_MAIN abondance
  #define CORE_AUBRAC 0
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 1
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//       CONFIG P32CHAB1V020
// ------------------------------
#elif CONFIG_P32CHAB1V020
  #define CORE_MAIN abondance
  #define CORE_AUBRAC 0
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 1
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//       CONFIG C32CHAB1V020
// ------------------------------
#elif CONFIG_C32CHAB1V020
  #define CORE_MAIN abondance
  #define CORE_AUBRAC 0
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 1
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//       CONFIG P32CHAB1V021
// ------------------------------
#elif CONFIG_P32CHAB1V021
  #define CORE_MAIN abondance
  #define CORE_AUBRAC 0
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 1
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//            DEFAULT
// ------------------------------
#else
  #define CORE_MAIN none
  #define CORE_AUBRAC 0
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NDATABIT 32
  #define NCOMMIT 0
  #define NCORECOMMIT 0
#endif

#define DBG_CORE_SIGNAL(core, num, signal) DBG_CORE_SIGNAL_(core, num, signal)
#define DBG_CORE_SIGNAL_(core, num, signal) \
  dut->io_o_dbg_##core##_##num##_##signal

#endif