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
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.kotest.matchers.types.shouldNotBeInstanceOf
import io.spine.logging.LogContext.Key
import io.spine.logging.MetadataKey
import io.spine.logging.backend.log4j2.given.MemoizingAppender
import io.spine.logging.backend.log4j2.given.StubLogData
import io.spine.logging.backend.log4j2.given.createLogger
import io.spine.logging.backend.log4j2.given.formatted
import org.apache.logging.log4j.core.LogEvent
import org.apache.logging.log4j.core.LoggerContext
import org.apache.logging.log4j.core.config.DefaultConfiguration
import org.apache.logging.log4j.core.config.builder.api.ConfigurationBuilderFactory
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests for [Log4j2LoggerBackend] running under a custom Log4j2 configuration.
 *
 * Unlike [Log4j2LoggerBackendSpec], whose loggers belong to the default
 * context, these tests create the logger in a private [LoggerContext] started
 * with a programmatically built configuration, taking the code path used when
 * an application provides its own `log4j2.xml`. The global logger context is
 * never reconfigured: the backend decides the formatting by the configuration
 * of the context owning its logger.
 *
 * With a custom configuration, the log message must not carry
 * the `[CONTEXT ... ]` suffix: the metadata goes to the context data map
 * of the log event, where a user-defined layout can render it, e.g., via `%X`.
 */
@DisplayName("Under a custom Log4j2 configuration, `Log4j2LoggerBackend` should")
internal class Log4j2CustomConfigSpec {

    private lateinit var loggerContext: LoggerContext
    private lateinit var backend: Log4j2LoggerBackend
    private lateinit var logged: List<LogEvent>
    private val lastLogged get() = logged.last()

    companion object {
        private val INT_KEY = MetadataKey.repeated<Int>("int")
        private val STR_KEY = MetadataKey.single<String>("str")
        private const val LITERAL = "Hello world"
    }

    @BeforeEach
    fun startCustomContext() {
        val suiteName = Log4j2CustomConfigSpec::class.java.simpleName
        val config = ConfigurationBuilderFactory.newConfigurationBuilder()
            .setConfigurationName(suiteName)
            .build()
        loggerContext = LoggerContext(suiteName)
        loggerContext.start(config)
        val appender = MemoizingAppender()
        val logger = loggerContext.createLogger(Log4j2CustomConfigSpec::class, appender)
        backend = Log4j2LoggerBackend(logger)
        logged = appender.events
    }

    @AfterEach
    fun stopCustomContext() {
        loggerContext.stop()
    }

    @Test
    fun `run against a non-default configuration`() {
        loggerContext.configuration.shouldNotBeInstanceOf<DefaultConfiguration>()
    }

    @Test
    fun `log a literal message`() {
        val literalData = StubLogData(LITERAL)
        backend.log(literalData)
        lastLogged.formatted shouldBe LITERAL
    }

    @Test
    fun `not append metadata to the message`() {
        val message = "Foo='bar'"
        val data = StubLogData(message)
            .addMetadata(INT_KEY, 23)
            .addMetadata(STR_KEY, "str value")
        backend.log(data)
        lastLogged.formatted shouldBe message
    }

    @Test
    fun `pass metadata via the context data map`() {
        val intValue = 23
        val strValue = "str value"
        val data = StubLogData(LITERAL)
            .addMetadata(INT_KEY, intValue)
            .addMetadata(STR_KEY, strValue)
        backend.log(data)
        lastLogged.contextData.toMap() shouldBe mapOf(
            INT_KEY.label to "$intValue",
            STR_KEY.label to strValue
        )
    }

    @Test
    fun `pass the cause of the log statement`() {
        val cause = Throwable("Original Cause")
        val data = StubLogData(LITERAL)
            .addMetadata(Key.LOG_CAUSE, cause)
        backend.log(data)
        lastLogged.thrown shouldBeSameInstanceAs cause
        lastLogged.formatted shouldBe LITERAL
        // The `cause` also lands in the context data map, mirroring
        // the upstream Flogger behavior.
        lastLogged.contextData.toMap() shouldBe mapOf(Key.LOG_CAUSE.label to "$cause")
    }

    @Test
    fun `decide the formatting per the context of the logger`() {
        // This backend's logger lives in the private context with
        // the custom configuration: the message stays plain.
        val custom = StubLogData(LITERAL).addMetadata(STR_KEY, "custom")
        backend.log(custom)
        lastLogged.formatted shouldBe LITERAL

        // A backend whose logger lives in the default context takes
        // the `DefaultConfiguration` branch in the same JVM.
        val defaultAppender = MemoizingAppender()
        val defaultLogger = createLogger(Log4j2CustomConfigSpec::class, defaultAppender)
        val defaultBackend = Log4j2LoggerBackend(defaultLogger)
        val plain = StubLogData(LITERAL).addMetadata(STR_KEY, "default")
        defaultBackend.log(plain)
        defaultAppender.events.last().formatted shouldBe
                "$LITERAL [CONTEXT str=\"default\" ]"
    }
}
