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

import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldNotBeInstanceOf
import io.spine.logging.backend.probe.MemoizingLoggerBackend
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests for [io.spine.logging.jvm.Logger].
 *
 * Fluent loggers are typically very simple classes whose only real
 * responsibility is to be a factory for specific API implementations.
 *
 * As such it needs very few tests itself.
 *
 * See [LogContextSpec] for the most tests related to base logging behavior.
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/test/java/com/google/common/flogger/FluentLoggerTest.java">
 *     Original Java code</a> for historical context.
 */
@DisplayName("`Middleman` should")
internal class LoggerSpec {

    @Test
    fun `provide a no-op API for disabled levels`() {
        val backend = MemoizingLoggerBackend()
        val logger = Logger(this::class, backend)
        backend.setLevel(Level.INFO)

        // Down to and including the configured log level are not no-op instances.
        logger.atSevere().shouldNotBeInstanceOf<LoggingApi.NoOp<*>>()
        logger.atWarning().shouldNotBeInstanceOf<LoggingApi.NoOp<*>>()
        logger.atInfo().shouldNotBeInstanceOf<LoggingApi.NoOp<*>>()

        logger.atSevere().shouldBeInstanceOf<Logger.Context>()
        logger.atWarning().shouldBeInstanceOf<Logger.Context>()
        logger.atInfo().shouldBeInstanceOf<Logger.Context>()

        // Below the configured log level, you only get no-op instances.
        logger.atFine().shouldBeInstanceOf<LoggingApi.NoOp<*>>()
        logger.atFiner().shouldBeInstanceOf<LoggingApi.NoOp<*>>()
        logger.atFinest().shouldBeInstanceOf<LoggingApi.NoOp<*>>()

        // Just verify that logs below the current log level are discarded.
        logger.atFine().log { "DISCARDED" }
        logger.atFiner().log { "DISCARDED" }
        logger.atFinest().log { "DISCARDED" }
        backend.loggedCount shouldBe 0

        // But those at or above are passed to the backend.
        logger.atInfo().log { "LOGGED" }
        backend.loggedCount shouldBe 1
        backend.setLevel(Level.OFF)
        logger.atSevere().shouldBeInstanceOf<LoggingApi.NoOp<*>>()
        backend.setLevel(Level.ALL)
        logger.atFinest().shouldNotBeInstanceOf<LoggingApi.NoOp<*>>()
    }
}
