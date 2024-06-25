/*
 * File: hw.h
 * Created Date: 2023-02-26 09:45:59 am                                        *
 * Author: Mathieu Escouteloup                                                 *
 * -----                                                                       *
 * Last Modified: 2024-06-25 02:19:13 pm
 * Modified By: Mathieu Escouteloup
 * -----                                                                       *
 * License: See LICENSE.md                                                     *
 * Copyright (c) 2024 HerdWare
 * -----                                                                       *
 * Description:                                                                *
 */


#ifndef HW_H
#define HW_H

// ******************************
//        HW CONFIGURATION
// ******************************
// ------------------------------
//         WAESP32AU1V010
// ------------------------------
#if defined(HW_WAESP32AU1V010) || defined(HW_WAESP32AU1V010F) || defined(HW_WAESP32AU1V010S0) || defined(HW_WAESP32AU1V010S1) || defined(HW_WAESP32AU1V011)
  #define CORE_MAIN aubrac
  #define CORE_AUBRAC 1
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 1
  #define NCORECOMMIT 1
// ------------------------------
//         WAESP32AU1V030
// ------------------------------
#elif defined(HW_WAESP32AU1V030)
  #define CORE_MAIN aubrac
  #define CORE_AUBRAC 1
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 1
  #define NCORECOMMIT 1
// ------------------------------
//         WAESP32AU1V210
// ------------------------------
#elif defined(HW_WAESP32AU1V210)
  #define CORE_MAIN aubrac
  #define CORE_AUBRAC 1
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 1
  #define NCORECOMMIT 1
// ------------------------------
//         WAESP32AU1V211
// ------------------------------
#elif defined(HW_WAESP32AU1V211)
  #define CORE_MAIN aubrac
  #define CORE_AUBRAC 1
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 0
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 1
  #define NCORECOMMIT 1
// ------------------------------
//         WAESP32SA1V020
// ------------------------------
#elif defined(HW_WAESP32SA1V020) || defined(HW_WAESP32SA1V021)
  #define CORE_MAIN salers
  #define CORE_AUBRAC 0
  #define CORE_SALERS 1
  #define CORE_ABONDANCE 0
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//         WAESP32SA1V030
// ------------------------------
#elif defined(HW_WAESP32SA1V030)
  #define CORE_MAIN salers
  #define CORE_AUBRAC 0
  #define CORE_SALERS 1
  #define CORE_ABONDANCE 0
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//         WAESP32AB1V000
// ------------------------------
#elif defined(HW_WAESP32AB1V000)
  #define CORE_MAIN abondance
  #define CORE_AUBRAC 0
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 1
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//         WAESP32AB1V200
// ------------------------------
#elif defined(HW_WAESP32AB1V200)
  #define CORE_MAIN abondance
  #define CORE_AUBRAC 0
  #define CORE_SALERS 0
  #define CORE_ABONDANCE 1
  #define NHART 1
  #define NDATABIT 32
  #define NCOMMIT 2
  #define NCORECOMMIT 2
// ------------------------------
//         WAESP32AB1V201
// ------------------------------
#elif defined(HW_WAESP32AB1V201)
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

#endif