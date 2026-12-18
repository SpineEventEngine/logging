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

package io.spine.logging

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests the most fundamental functionality of the `spine-logging` library.
 *
 * This test suite is meant to be implemented in particular Spine modules
 * to verify the actual logging is happening in real conditions.
 *
 * To add this suite to an arbitrary module, create a new test that extends
 * from this class. No additional code is needed.
 *
 * For example:
 *
 * ```
 * class LoggingSmokeTest : AbstractLoggingSmokeTest()
 * ```
 *
 * Make sure, the `spine-logging-smoke-test` library is on the test classpath:
 *
 * ```
 * testImplementation(Spine.Logging.smokeTest)
 * ```
 *
 * ## Implementation details
 *
 * Tests assert the logged messages using [tapJavaLogging] util. This util writes
 * a stream of the logged messages into a plain [String], which then makes it possible
 * to assert the result.
 *
 * The messages are captured by a custom Java Logging Handler. This approach is less
 * fair compared to interception of `out` and `err` streams, but a way simpler
 * and more reliable. Inserting of a “listening handler” into Java Logging makes
 * tests dependable on a specific backend, but eliminates difficulties with interception of
 * the default streams.
 */
@Suppress("FunctionNaming", "FunctionName")
@DisplayName("Spine Logging should")
public abstract class AbstractLoggingSmokeTest {

    private val message = "some logging text"

    @Test
    public fun `log by implementing 'WithLogging' interface`() {
        val loggingInstance = WithLoggingClass()
        val output = tapJavaLogging {
            loggingInstance.logSomething(message)
        }

        output shouldContain WithLoggingClass::class.qualifiedName!!
        output shouldContain Level.INFO.name
        output shouldContain message
    }

    @Test
    public fun `log using instance of 'JvmLogger'`() {
        val loggingClass = AbstractLoggingSmokeTest::class
        val logger = LoggingFactory.loggerFor(loggingClass).also {
            it::class shouldBe Logger::class
        }
        val output = tapJavaLogging {
            logger.atInfo()
                .log { message }
        }

        output shouldContain loggingClass.qualifiedName!!
        output shouldContain Level.INFO.name
        output shouldContain message
    }
}

private class WithLoggingClass : WithLogging {
    fun logSomething(msg: String) {
        logger.atInfo().log { msg }
    }
}
