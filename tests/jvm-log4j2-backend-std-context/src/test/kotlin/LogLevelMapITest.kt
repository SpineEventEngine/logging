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

import io.spine.logging.backend.Platform
import io.kotest.matchers.shouldBe
import io.spine.logging.Level
import io.spine.logging.backend.log4j2.Log4j2BackendFactory
import io.spine.logging.context.BaseLogLevelMapTest
import io.spine.logging.context.std.StdContextDataProvider
import io.spine.logging.testing.Log4j2Recorder
import io.spine.logging.testing.Recorder
import org.junit.jupiter.api.Test

/**
 * This is a non-abstract integration test of [LogLevelMap][io.spine.logging.context.LogLevelMap]
 * executed in the project in which the logging backend is based on Log4j2.
 *
 * Please see `build.gradle.kts` of this module for the details.
 */
internal class LogLevelMapITest: BaseLogLevelMapTest() {

    override fun createRecorder(loggerName: String, minLevel: Level): Recorder =
        Log4j2Recorder(loggerName, minLevel)

    @Test
    fun `should use 'Log4j2LoggerBackend`() {
        val loggerName = this::class.qualifiedName!!
        val platformProvided = Platform.getBackend(loggerName)
        val factoryProvided = Log4j2BackendFactory().create(loggerName)
        platformProvided::class shouldBe factoryProvided::class
    }

    @Test
    fun `should use 'StdContextDataProvider'`() {
        val provider = Platform.getContextDataProvider()
        provider::class shouldBe StdContextDataProvider::class
    }
}
