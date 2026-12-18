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

package io.spine.logging.backend.system.given

import com.google.errorprone.annotations.Immutable
import com.google.errorprone.annotations.ThreadSafe
import io.spine.logging.LogSite
import io.spine.logging.backend.LogCallerFinder
import io.spine.logging.AbstractLogger
import kotlin.reflect.KClass

/**
 * No-op implementation of [LogCallerFinder].
 */
@Immutable
@ThreadSafe
internal class NoOpCallerFinder : LogCallerFinder() {

    /**
     * Throws [IllegalStateException].
     */
    override fun findLoggingClass(loggerClass: KClass<out AbstractLogger<*>>): String =
        throw UnsupportedOperationException()

    /**
     * Throws [IllegalStateException].
     */
    override fun findLogSite(loggerApi: KClass<*>, stackFramesToSkip: Int): LogSite =
        throw UnsupportedOperationException()
}
