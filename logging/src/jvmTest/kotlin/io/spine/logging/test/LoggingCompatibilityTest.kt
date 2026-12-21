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

package io.spine.logging.test

import io.kotest.matchers.string.shouldContain
import io.spine.logging.LoggingFactory
import io.spine.logging.log
import io.spine.logging.logVarargs
import io.spine.logging.testing.tapConsole
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests to verify that the logging API works correctly after removing formatting infrastructure.
 *
 * This test suite merely ensures that there are these functions.
 */
@Suppress("DEPRECATION")
@DisplayName("Logging API should provide extension functions for")
internal class LoggingCompatibilityTest {

    private val logger = LoggingFactory.loggerFor(this::class)

    @Test
    fun `string literal`() {
        logger.atInfo().log("String literal message")
    }

    @Test
    fun `formatted string and single argument`() {
        val output = tapConsole {
            logger.atInfo().log("Formatted message: %s", "test")
        }
        output shouldContain "Formatted message: test"
    }

    @Test
    fun `formatted string and multiple arguments`() {
        val output = tapConsole {
            logger.atInfo().log("Multiple args: %s, %d, %s", "first", 42, "third")
        }
        output shouldContain "Multiple args: first, 42, third"
    }

    @Test
    fun `accepting array as 'varargs'`() {
        val output = tapConsole {
            val args = arrayOf<Any?>("arg1", "arg2")
            // Unlike Java, Kotlin requires the spread operator to pass
            // an array as `vararg` arguments.
            logger.atInfo().logVarargs("Message with array: %s %s", *args)
        }
        output shouldContain "Message with array: arg1 arg2"
    }
}
