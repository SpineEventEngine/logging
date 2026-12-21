/*
 * Copyright 2023, The Flogger Authors.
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

import io.spine.logging.AbstractLogger
import io.spine.logging.Level
import io.spine.logging.LogContext
import io.spine.logging.LoggingApi
import io.spine.logging.backend.LoggerBackend

/**
 * Dynamically reconfigurable logger for testing backend
 * and context implementations.
 *
 * This logger has specific methods for injecting timestamps
 * and forcing log statements.
 *
 * @see <a href="https://rb.gy/smalv">
 *     Original Java code</a> for historical context.
 */
internal class ConfigurableLogger(backend: LoggerBackend) :
    AbstractLogger<ConfigurableLogger.Api>(backend) {

    companion object {
        // Midnight Jan 1st, 2000 (GMT)
        private const val DEFAULT_TIMESTAMP_NANOS = 946684800000000000L
    }

    /**
     * Non-wildcard logging API for the [ConfigurableLogger].
     */
    interface Api : LoggingApi<Api>

    /**
     * Logs at the given level with the fixed [DEFAULT_TIMESTAMP_NANOS].
     */
    override fun at(level: Level): Api =
        at(level, DEFAULT_TIMESTAMP_NANOS)

    /**
     * Logs at the given level with the specified nanosecond timestamp.
     */
    fun at(level: Level, timestampNanos: Long): Api =
        Context(level, false, timestampNanos)

    /**
     * Forces logging at the given level with the specified nanosecond timestamp.
     */
    fun forceAt(level: Level, timestampNanos: Long = DEFAULT_TIMESTAMP_NANOS): Api =
        Context(level, true, timestampNanos)

    /**
     * Context that implements the logger's [Api].
     */
    private inner class Context(level: Level, isForced: Boolean, timestampNanos: Long) :
        LogContext<ConfigurableLogger, Api>(level, isForced, timestampNanos), Api {

        override fun getLogger(): ConfigurableLogger = this@ConfigurableLogger

        override fun api(): Api  = this

        override fun noOp(): Api = throw UnsupportedOperationException()
    }
}
