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

package io.spine.logging.backend.jul

import io.spine.logging.backend.jul.given.MemoizingJulBackend
import io.spine.logging.backend.jul.given.MemoizingLogger
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.spine.logging.Level
import io.spine.logging.toJavaLogging
import java.util.logging.LogRecord
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

/**
 * Tests for [AbstractJulBackend].
 *
 * @see <a href="https://rb.gy/tuo9x">Original Java code</a> for historical context.
 */
@DisplayName("`AbstractJulBackend` should")
internal class AbstractJulBackendSpec {

    private val logger = MemoizingLogger("unused", Level.INFO)
    private val backend = MemoizingJulBackend(logger)

    @Test
    fun `say whether logging is enabled for the given level`() {
        backend.isLoggable(Level.INFO).shouldBeTrue()
        backend.isLoggable(Level.FINE).shouldBeFalse()
    }

    @Nested inner class
    `when unforced` {

        private val forced = false

        @Test
        fun `log at an enabled level using the underlying logger`() {
            val message = "Enabled and Unforced"
            val record = LogRecord(Level.INFO, message)
            backend.log(record, forced)
            logger.captured shouldBe message
            logger.published shouldBe message
            backend.wasForcingLoggerUsed.shouldBeFalse()
        }

        @Test
        fun `not log at a disabled level`() {
            val message = "Disabled and Unforced"
            val record = LogRecord(Level.FINE, message)
            backend.log(record, forced)
            logger.captured shouldBe message // Passed to the logger.
            logger.published.shouldBeNull() // But not published.
            backend.wasForcingLoggerUsed.shouldBeFalse()
        }
    }

    @Nested inner class
    `when forced` {

        private val forced = true

        @Test
        fun `log at an enabled level using the underlying logger`() {
            // Forced and unforced logging is treated the same way
            // if the used level is enabled.
            val message = "Enabled and Forced"
            val record = LogRecord(Level.INFO, message)
            backend.log(record, forced)
            logger.captured shouldBe message
            logger.published shouldBe message
            backend.wasForcingLoggerUsed.shouldBeFalse()
        }

        /**
         * Tests how the abstract backend pushes a forced log statement
         * through a disabled level.
         *
         * To achieve this, it creates another logger without any
         * level restrictions:
         *
         * ```
         * val forcingLogger = crateOrGetForcingLogger(underlyingLogger)
         * forcingLogger.setLevel(Level.ALL)
         * forcingLogger.log(...)
         * ```
         *
         * The underlying logger will not receive a call to `Logger.log()`.
         * This method will be called upon a forcing logger. But when a forcing
         * logger calls log handlers, the parental handlers are also called.
         */
        @Test
        fun `log at a disabled level using a special forcing logger`() {
            val message = "Disabled and Forced"
            val record = LogRecord(Level.FINE, message)
            backend.log(record, forced)
            logger.captured.shouldBeNull()
            logger.published shouldBe message
            backend.wasForcingLoggerUsed.shouldBeTrue()
        }
    }
}
