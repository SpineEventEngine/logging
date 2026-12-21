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

package io.spine.logging.backend.system

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.spine.logging.backend.system.given.FixedTime
import io.spine.logging.backend.system.given.StubLoggerBackend
import io.spine.logging.backend.system.given.StubLoggerBackendFactory
import io.spine.logging.backend.system.given.NoOpCallerFinder
import io.spine.logging.backend.system.given.StubBackendFactoryService
import io.spine.logging.backend.system.given.StubClockService
import io.spine.logging.backend.system.given.StubContextDataProviderService
import io.spine.logging.context.ContextDataProvider
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests [DefaultPlatform].
 *
 * This test suite checks that the internal implementation of the configured
 * platform “plugins” works as expected, but it doesn't really test
 * the singleton behavior, since the precise platform loaded at runtime
 * can vary in details.
 *
 * @see <a href="https://rb.gy/550xu">Original Java code</a> for historical context.
 */
@DisplayName("`DefaultPlatform` should")
internal class DefaultPlatformSpec {

    private val factory = StubLoggerBackendFactory()
    private val context = ContextDataProvider.getNoOpProvider()
    private val clock = FixedTime()
    private val caller = NoOpCallerFinder()
    private var platform = object : DefaultPlatform(factory, context, clock, caller) { }

    @Test
    fun `use the given factory to create backend instances`() {
        val loggerName = "logger.name"
        val backend = platform.doGetBackendImpl(loggerName)
        backend.loggerName shouldContain loggerName
        backend::class shouldBe StubLoggerBackend::class
    }

    @Test
    fun `return the configured context provider`() {
        val contextProvider = platform.doGetContextDataProviderImpl()
        contextProvider shouldBeSameInstanceAs context
    }

    @Test
    fun `use the given clock to provide the current time`() {
        val randomTimestamp = Math.random().toLong()
        clock.returnedTimestamp = randomTimestamp
        val timestamp = platform.doGetCurrentTimeNanosImpl()
        timestamp shouldBe randomTimestamp
    }

    @Test
    fun `return the configured caller finder`() {
        val callerFinder = platform.doGetCallerFinderImpl()
        callerFinder shouldBeSameInstanceAs caller
    }

    @Test
    fun `return a human-readable string describing the platform configuration`() {
        val configInfo = platform.doGetConfigInfoImpl().trimEnd()
        val expectedConfig = """
            Platform: ${platform.javaClass.name}
            BackendFactory: $factory
            Clock: $clock
            ContextDataProvider: $context
            LogCallerFinder: $caller
        """.trimIndent()
        configInfo shouldBe expectedConfig
    }

    @Test
    fun `load services from the classpath`() {
        val platform = DefaultPlatform()
        val configInfo = platform.doGetConfigInfoImpl().trimEnd()
        val expectedServices = setOf(
            "BackendFactory: ${StubBackendFactoryService::class.java.name}",
            "Clock: ${StubClockService::class.java.name}",
            "ContextDataProvider: ${StubContextDataProviderService::class.java.name}"
        )
        expectedServices.forEach { service ->
            configInfo shouldContain service
        }
    }
}
