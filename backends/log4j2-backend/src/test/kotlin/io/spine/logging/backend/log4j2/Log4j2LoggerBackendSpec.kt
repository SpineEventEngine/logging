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

package io.spine.logging.backend.log4j2

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.spine.logging.LogContext.Key
import io.spine.logging.LogSite
import io.spine.logging.MetadataKey
import io.spine.logging.backend.log4j2.given.MemoizingAppender
import io.spine.logging.backend.log4j2.given.StubLogData
import io.spine.logging.backend.log4j2.given.StubLogSite
import io.spine.logging.backend.log4j2.given.createLogger
import io.spine.logging.backend.log4j2.given.formatted
import io.spine.logging.toLevel
import org.apache.logging.log4j.core.LogEvent
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

// These aliases help to distinguish different levels without FQN.
private typealias JulLevel = java.util.logging.Level
private typealias Log4jLevel = org.apache.logging.log4j.Level

/**
 * Tests for [Log4j2LoggerBackend].
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/log4j2/src/test/java/com/google/common/flogger/backend/log4j2/Log4j2Test.java">
 *     Original Java code</a> for historical context.
 */
@DisplayName("`Log4j2LoggerBackendSpec` should")
internal class Log4j2LoggerBackendSpec {

    private lateinit var backend: Log4j2LoggerBackend
    private lateinit var logged: List<LogEvent>
    private val lastLogged get() = logged.last()

    companion object {
        private val INT_KEY = MetadataKey.repeated<Int>("int")
        private val STR_KEY = MetadataKey.single<String>("str")
        private const val LITERAL = "Hello world"
    }

    @BeforeEach
    fun setUp() {
        val memoizingAppender = MemoizingAppender()
        val logger = createLogger(Log4j2LoggerBackendSpec::class, memoizingAppender)
        backend = Log4j2LoggerBackend(logger)
        logged = memoizingAppender.events
    }

    @Test
    fun `log a literal message`() {
        val literalData = StubLogData(LITERAL)
        backend.log(literalData)
        lastLogged.formatted shouldBe LITERAL
    }

    @Test
    fun `use the default level`() {
        val defaultLevel = Log4jLevel.INFO // By default Log4j settings.
        val data = StubLogData(LITERAL)
        backend.log(data)
        lastLogged.level shouldBe defaultLevel
    }

    @Nested
    inner class
    `append metadata` {

        @Test
        fun `with custom keys`() {
            val intValue = 23
            val strValue = "str value"
            val msg = "Foo='bar'"
            val data = StubLogData(msg)
                .addMetadata(INT_KEY, intValue)
                .addMetadata(STR_KEY, strValue)
            backend.log(data)
            val expectedMessage = msg
            val expectedMetadata = "int=$intValue str=\"$strValue\""
            lastLogged.formatted shouldBe "$expectedMessage [CONTEXT $expectedMetadata ]"
        }

        @Test
        fun `with log cause`() {
            val cause = Throwable("Original Cause")
            val data = StubLogData(LITERAL)
                .addMetadata(Key.LOG_CAUSE, cause)
            backend.log(data)
            lastLogged.thrown shouldBeSameInstanceAs cause
        }
    }

    @Test
    fun `match Java logging levels`() {
        val expectedMatches = mapOf(
            JulLevel.FINEST to Log4jLevel.TRACE,
            JulLevel.FINER to Log4jLevel.TRACE,
            JulLevel.FINE to Log4jLevel.DEBUG,
            JulLevel.CONFIG to Log4jLevel.DEBUG,
            JulLevel.INFO to Log4jLevel.INFO,
            JulLevel.WARNING to Log4jLevel.WARN,
            JulLevel.SEVERE to Log4jLevel.ERROR
        )
        expectedMatches.forEach { (julLevel, expectedLog4jLevel) ->
            val message = julLevel.name
            val data = StubLogData(message)
                .setLevel(julLevel.toLevel())
            backend.log(data)
            lastLogged.level shouldBe expectedLog4jLevel
            lastLogged.formatted shouldBe message
        }
    }

    @Nested
    inner class
    `handle a logging error` {

        private val error = IllegalStateException("Malformed log statement")

        @Test
        fun `re-targeting low-level records to WARN`() {
            val data = StubLogData(LITERAL).setLevel(JulLevel.FINE.toLevel())
            backend.handleError(error, data)
            lastLogged.level shouldBe Log4jLevel.WARN
            lastLogged.thrown shouldBeSameInstanceAs error
            lastLogged.formatted shouldContain "LOGGING ERROR: ${error.message}"
            lastLogged.formatted shouldContain LITERAL
        }

        @Test
        fun `keeping the level of severe records`() {
            val data = StubLogData(LITERAL).setLevel(JulLevel.SEVERE.toLevel())
            backend.handleError(error, data)
            lastLogged.level shouldBe Log4jLevel.ERROR
            lastLogged.thrown shouldBeSameInstanceAs error
        }
    }

    @Nested
    inner class
    `append log site` {

        @Test
        fun `with full information`() {
            val logSite = StubLogSite("<class>", "<method>", 42, "<file>")
            testLogSite(logSite)
        }

        @Test
        fun `without source file`() {
            val logSite = StubLogSite("<class>", "<method>", 42, null)
            testLogSite(logSite)
        }

        @Test
        fun `without line number and source file`() {
            val logSite = StubLogSite("<class>", "<method>", -1, null)
            testLogSite(logSite)
        }

        private fun testLogSite(logSite: LogSite) {
            val data = StubLogData("")
                .setLogSite(logSite)
            backend.log(data)
            val actual = lastLogged.source
            with(actual) {
                className shouldBe logSite.className
                methodName shouldBe logSite.methodName
                lineNumber shouldBe logSite.lineNumber
                fileName shouldBe logSite.fileName
            }
        }
    }
}
