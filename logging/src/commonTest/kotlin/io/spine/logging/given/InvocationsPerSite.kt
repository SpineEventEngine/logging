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

/**
 * Number of invocations to be performed in tests for a single log site,
 * along with the configured rate limitation.
 */
internal class LogSiteInvocations(
    private val logSite: LogSite,
    private val rate: Int,
    private val invocations: Int
) {
    operator fun component1() = logSite
    operator fun component2() = rate
    operator fun component3() = invocations
}

/**
 * Collections of [LogSiteInvocations].
 *
 * The class provides a convenient method to fulfill the collection.
 */
internal class InvocationsPerSite(
    private val list: MutableList<LogSiteInvocations> = mutableListOf()
) : Collection<LogSiteInvocations> by list {

    /**
     * Adds a new [LogSiteInvocations] with the given parameters.
     */
    fun add(logSite: LogSite, rate: Int, invocations: Int): InvocationsPerSite {
        val logSiteInvocation = LogSiteInvocations(logSite, rate, invocations)
        list.add(logSiteInvocation)
        return this
    }
}
