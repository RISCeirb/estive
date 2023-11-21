/*
 * File: configs.h
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2023-11-03 04:34:16 pm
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
//       CONFIG WAESP32AU1V010
// ------------------------------
#if defined(CONFIG_WAESP32AU1V010) || defined(CONFIG_WAESP32AU1V011)
  #define CORE_MAIN aubrac
  #define CORE_AUBRAC 1
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 1
  #define NCORECOMMIT 1
// ------------------------------
//       CONFIG WAESC32AU1V010
// ------------------------------
#elif defined(CONFIG_WAESC32AU1V010)
  #define CORE_MAIN aubrac
  #define CORE_AUBRAC 1
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 1
  #define NCORECOMMIT 1
// ------------------------------
//       CONFIG WAESP32AU1V030
// ------------------------------
#elif defined(CONFIG_WAESP32AU1V030)
  #define CORE_MAIN aubrac
  #define CORE_AUBRAC 1
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 1
  #define NCORECOMMIT 1
// ------------------------------
//       CONFIG WAESP32AU1V210
// ------------------------------
#elif defined(CONFIG_WAESP32AU1V210)
  #define CORE_MAIN aubrac
  #define CORE_AUBRAC 1
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 1
  #define NCORECOMMIT 1
// ------------------------------
//       CONFIG WAESC32AU1V210
// ------------------------------
#elif defined(CONFIG_WAESC32AU1V210)
  #define CORE_MAIN aubrac
  #define CORE_AUBRAC 1
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 1
  #define NCORECOMMIT 1
// ------------------------------
//       CONFIG WAESP32AU1V211
// ------------------------------
#elif defined(CONFIG_WAESP32AU1V211)
  #define CORE_MAIN aubrac
  #define CORE_AUBRAC 1
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 1
  #define NCORECOMMIT 1
// ------------------------------
//       CONFIG WAESP32SA1V020
// ------------------------------
#elif defined(CONFIG_WAESP32SA1V020) || defined(CONFIG_WAESP32SA1V021)
  #define CORE_MAIN salers
  #define CORE_AUBRAC 0
  #define CORE_SALERS 1
  #define CORE_ABONDANCE 0
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//       CONFIG WAESP32SA1V030
// ------------------------------
#elif defined(CONFIG_WAESP32SA1V030)
  #define CORE_MAIN salers
  #define CORE_AUBRAC 0
  #define CORE_SALERS 1
  #define CORE_ABONDANCE 0
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//       CONFIG WAESP32AB1V000
// ------------------------------
#elif defined(CONFIG_WAESP32AB1V000)
  #define CORE_MAIN abondance
  #define CORE_AUBRAC 0
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 1
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//       CONFIG WAESC32AB1V000
// ------------------------------
#elif defined(CONFIG_WAESC32AB1V000)
  #define CORE_MAIN abondance
  #define CORE_AUBRAC 0
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 1
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//       CONFIG WAESP32AB1V200
// ------------------------------
#elif defined(CONFIG_WAESP32AB1V200)
  #define CORE_MAIN abondance
  #define CORE_AUBRAC 0
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 1
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//       CONFIG WAESC32AB1V200
// ------------------------------
#elif defined(CONFIG_WAESC32AB1V200)
  #define CORE_MAIN abondance
  #define CORE_AUBRAC 0
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 1
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//       CONFIG WAESP32AB1V201
// ------------------------------
#elif defined(CONFIG_WAESP32AB1V201)
  #define CORE_MAIN abondance
  #define CORE_AUBRAC 0
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 1
  #define NHART 1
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
  #define NHART 0
  #define NDATABIT 32
  #define NCOMMIT 0
  #define NCORECOMMIT 0
#endif

#define DBG_CORE_SIGNAL(core, num, signal) DBG_CORE_SIGNAL_(core, num, signal)
#define DBG_CORE_SIGNAL_(core, num, signal) \
  dut->io_o_dbg_##core##_##num##_##signal

#endif