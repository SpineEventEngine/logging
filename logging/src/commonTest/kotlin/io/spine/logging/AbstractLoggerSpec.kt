/*
 * Copyright 2019, The Flogger Authors.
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

package io.spine.logging

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.string.shouldBeEmpty
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldContainIgnoringCase
import io.kotest.matchers.string.shouldMatch
import io.kotest.matchers.string.shouldNotContain
import io.spine.logging.backend.LogData
import io.spine.logging.backend.LoggingException
import io.spine.logging.given.ConfigurableLogger
import io.spine.logging.given.FormattingBackend
import io.spine.logging.testing.tapConsole
import kotlin.text.RegexOption.DOT_MATCHES_ALL
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests for [AbstractLogger].
 *
 * An abstract logger is a factory for instances of fluent logging APIs,
 * used to build log statements via method chaining.
 *
 * See [LogContextSpec] for the most tests related to base logging behavior.
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/test/java/com/google/common/flogger/AbstractLoggerTest.java">
 *     Original Java code</a> for historical context.
 */
@DisplayName("`AbstractLogger` should")
internal class AbstractLoggerSpec {

    private val backend = FormattingBackend()
    private val logger = ConfigurableLogger(backend)

    companion object {

        /**
         * The same as in [AbstractLogger.reportError] method.
         */
        private const val LOGGING_ERROR = "logging error"

        /**
         * Matches ISO 8601 date/time format.
         *
         * The [DOT_MATCHES_ALL] option makes `.*` match line terminators as well.
         *
         * @see <a href="https://cr.openjdk.org/~iris/se/17/latestSpec/api/java.base/java/text/SimpleDateFormat.html">
         *     SimpleDateFormat</a>
         */
        private val TIMESTAMP_PREFIX =
            "\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}[-+]\\d{4}: .*"
                .toRegex(DOT_MATCHES_ALL)
    }

    @Test
    fun `report exceptions`() {
        val exception = IllegalStateException("Ooopsie")
        val bad: Any = ThrowingAny(exception)

        val output = tapConsole {
            logger.atInfo().log { "Bad value: $bad." }
        }

        backend.logged.shouldBeEmpty()
        output shouldMatch TIMESTAMP_PREFIX
        output shouldContain LOGGING_ERROR
        output shouldContain "${exception.stackTrace[0]}"
        output shouldContain "${exception::class.simpleName}: ${exception.message}"
    }

    /**
     * Tests a worst-case scenario whereby an object's `toString()` method throws
     * an exception, which itself throws an exception on a `toString()` call.
     */
    @Test
    fun `report nested exceptions`() {
        val innerException = IllegalStateException("<<IGNORED>>")
        val outerException = object : IllegalStateException("Ooopsie") {
            @Suppress("unused")
            private val serialVersionUID: Long = 42L
            override fun toString(): String = throw innerException // It is a nested throwing.
        }
        val bad: Any = ThrowingAny(outerException)

        val output = tapConsole {
            logger.atInfo().log { "Bad value: $bad." }
        }

        backend.logged.shouldBeEmpty()
        output shouldMatch TIMESTAMP_PREFIX
        output shouldContain LOGGING_ERROR

        // Exception class is not printed in this case.
        output shouldContain outerException.message!!
        // Also, the inner exception is not handled.
        output shouldNotContain innerException.message!!
    }

    @Test
    fun `guard from significant recursion`() {
        val bad: Any = object : Any() {
            override fun toString(): String {
                logger.atInfo().log { "recursion: $this" }
                return "<unused>"
            }
        }

        val output = tapConsole {
            logger.atInfo().log { "Evil value: $bad." }
        }

        // Defined by `AbstractLogger.MAX_ALLOWED_RECURSION_DEPTH` constant.
        backend.logged.shouldHaveSize(100)

        output shouldMatch TIMESTAMP_PREFIX
        output shouldContain LOGGING_ERROR
        output shouldContain this::class.simpleName!!
        output shouldContainIgnoringCase "unbounded recursion in log statement"
    }

    @Test
    fun `map convenience methods to the matching levels`() {
        val loggedLevels = mutableListOf<Level>()
        val backend = object : FormattingBackend() {
            override fun log(data: LogData) {
                loggedLevels.add(data.level)
            }
        }
        val logger = ConfigurableLogger(backend)

        logger.atSevere().log { "severe" }
        logger.atError().log { "error" }
        logger.atWarning().log { "warning" }
        logger.atInfo().log { "info" }
        logger.atConfig().log { "config" }
        logger.atFine().log { "fine" }
        logger.atDebug().log { "debug" }
        logger.atFiner().log { "finer" }
        logger.atTrace().log { "trace" }
        logger.atFinest().log { "finest" }

        loggedLevels shouldContainExactly listOf(
            Level.SEVERE, Level.ERROR, Level.WARNING, Level.INFO, Level.CONFIG,
            Level.FINE, Level.DEBUG, Level.FINER, Level.TRACE, Level.FINEST,
        )
    }

    @Test
    fun `allow logging exceptions thrown by a backend`() {
        val backend = object : FormattingBackend() {
            override fun log(data: LogData) = throw LoggingException("allowed")
        }
        val logger = ConfigurableLogger(backend)

        val output = tapConsole {
            shouldThrow<LoggingException> {
                logger.atInfo().log()
            }
        }

        backend.logged.shouldBeEmpty()
        output.shouldBeEmpty()
    }

    @Test
    @Suppress("TooGenericExceptionThrown") // Plain `Error` is OK for tests.
    fun `allow logging errors thrown by a backend`() {
        val backend = object : FormattingBackend() {
            override fun log(data: LogData) = throw Error("allowed")
        }
        val logger = ConfigurableLogger(backend)

        val output = tapConsole {
            shouldThrow<Error> {
                logger.atInfo().log()
            }
        }

        backend.logged.shouldBeEmpty()
        output.shouldBeEmpty()
    }
}

/**
 * An [Any] that throws the given [exception] on call to [toString].
 */
@Suppress("ExceptionRaisedInUnexpectedLocation") // Intentional throwing in `toString()`.
private class ThrowingAny(private val exception: Exception) {
    override fun toString(): String = throw exception
}
