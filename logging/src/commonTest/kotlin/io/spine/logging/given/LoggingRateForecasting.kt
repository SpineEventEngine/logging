/*
 * Copyright 2026 CodeMatters, Lda.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file
 * except in compliance with the License. You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under
 * the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language governing permissions
 * and limitations under the License.
 */

package io.spine.logging.given

import io.spine.logging.LogSite
import io.spine.logging.LoggingApi

/**
 * This file contains methods that calculate the expected logging rate
 * for test assertions.
 */

/**
 * Calculates how many times a logging statement should be executed when
 * its execution rate is limited by [LoggingApi.every] method.
 *
 * @param invocations
 *          number of times a logging statement is invoked.
 * @param invocationRateLimit
 *          the configured rate limitation.
 */
@Suppress("SameParameterValue") // Extracted to a method for better readability.
internal fun expectedRuns(invocations: Int, invocationRateLimit: Int): Int {
    val sureExecutions = invocations / invocationRateLimit
    val hasRemainder = invocations % invocationRateLimit != 0
    return sureExecutions + if (hasRemainder) 1 else 0
}

/**
 * Calculates how many times a logging statement should be executed for each
 * enum value when the execution rate is limited by [LoggingApi.every] method.
 *
 * @param invocations
 *          number of times a logging statement is invoked for each enum value.
 * @param invocationRateLimit
 *          the configured rate limitation.
 */
@Suppress("SameParameterValue") // Extracted to a method for better readability.
@JvmName("expectedRunsPerTask") // JVM has a problem with the conflicting erasures.
internal fun expectedRuns(
    invocations: Map<Task, Int>,
    invocationRateLimit: Int,
): Map<Task, Int> = invocations.mapValues { entry ->
    expectedRuns(entry.value, invocationRateLimit)
}

/**
 * Calculates how many times a logging statement should be executed for each
 * combination of enum values when the execution rate is limited by
 * [LoggingApi.every] method.
 *
 * @param invocations
 *          number of times a logging statement is invoked for each combination
 *          of enum values.
 * @param invocationRateLimit
 *          the configured rate limitation.
 */
@Suppress("SameParameterValue") // Extracted to a method for better readability.
@JvmName("expectedRunsPerTasks") // JVM has a problem with the conflicting erasures.
internal fun expectedRuns(
    invocations: Map<Set<Task>, Int>,
    invocationRateLimit: Int,
): Map<Set<Task>, Int> = invocations.mapValues { entry ->
    expectedRuns(entry.value, invocationRateLimit)
}

/**
 * Calculates how many times a logging statement should be executed for each
 * log site in [invocations] collection, when the execution rate is limited
 * by [LoggingApi.every] method.
 */
@Suppress("SameParameterValue") // Extracted to a method for better readability.
internal fun expectedRuns(invocations: InvocationsPerSite): Map<LogSite, Int>
= invocations.associate { (logSite, rate, invocations) ->
    logSite to expectedRuns(invocations, rate)
}

/**
 * Calculates how many times a logging statement should be executed when
 * its execution rate is limited by [LoggingApi.atMostEvery] method.
 *
 * @param invocations
 *          number of times a logging statement is invoked.
 * @param intervalMillis
 *          time interval between each two invocations.
 * @param intervalLimitMillis
 *          the configured rate limitation.
 */
@Suppress("SameParameterValue") // Extracted to a method for better readability.
internal fun expectedRuns(invocations: Int, intervalMillis: Long, intervalLimitMillis: Int): Int {
    var result = 1
    var lastInvocationMillis = 0L
    var elapsedMillis = 0L

    repeat(invocations - 1) {
        elapsedMillis += intervalMillis
        if (elapsedMillis - lastInvocationMillis >= intervalLimitMillis) {
            lastInvocationMillis = elapsedMillis
            result++
        }
    }

    return result
}

/**
 * Calculates the expected timestamps at which a logging statement should be
 * executed when [interval][LoggingApi.atMostEvery] rate limit is configured.
 *
 * @param invocations
 *          number of times a logging statement is invoked.
 * @param intervalMillis
 *          time interval between each two invocations.
 * @param intervalLimitMillis
 *          the configured rate limitation.
 */
@Suppress("SameParameterValue") // Extracted to a method for better readability.
internal fun expectedTimestamps(
    invocations: Int,
    intervalMillis: Long,
    intervalLimitMillis: Int,
): List<Long> {

    val result = mutableListOf(0L)
    var currentMillis = 0L
    var lastLoggedMillis = 0L

    for (i in 1..invocations) {
        if (currentMillis >= lastLoggedMillis + intervalLimitMillis) {
            result.add(currentMillis)
            lastLoggedMillis = currentMillis
        }
        currentMillis += intervalMillis

    }

    return result
}

/**
 * Calculates the expected time and serial stamps at which a logging statement
 * should be executed when [interval][LoggingApi.atMostEvery] and
 * [invocation][LoggingApi.every] rate limits are configured simultaneously.
 *
 * @param invocations
 *          number of times a logging statement is invoked.
 * @param intervalMillis
 *          time interval between each two invocations.
 * @param intervalLimitMillis
 *          the configured time rate limitation.
 * @param invocationRateLimit
 *          the configured invocation rate limitation.
 */
@Suppress("SameParameterValue") // Extracted to a method for better readability.
internal fun expectedStamps(
    invocations: Int,
    intervalMillis: Long,
    intervalLimitMillis: Int,
    invocationRateLimit: Int,
): List<Pair<Int, Long>> {

    val result = mutableListOf(1 to 0L) // The first invocation is always logged.
    var currentMillis = 0L
    var lastLoggedMillis = 0L
    var lastInvoked = 0

    for (invocationN in 2..invocations) {
        currentMillis += intervalMillis

        if (currentMillis < lastLoggedMillis + intervalLimitMillis) {
            continue
        }
        if (invocationN - lastInvoked < invocationRateLimit) {
            continue
        }

        result.add(invocationN to currentMillis)
        lastLoggedMillis = currentMillis
        lastInvoked = invocationN
    }

    return result
}
