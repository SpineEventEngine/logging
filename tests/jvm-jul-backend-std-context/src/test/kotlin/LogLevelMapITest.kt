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
import io.spine.logging.backend.jul.JulBackendFactory
import io.spine.logging.context.JulLogLevelMapTest
import io.spine.logging.context.std.StdContextDataProvider

/**
 * This is a non-abstract integration test of [LogLevelMap][io.spine.logging.context.LogLevelMap]
 * executed in the project in which logging contexts implemented using `spine-logging-std-context`.
 *
 * Please see `build.gradle.kts` of this module for the details.
 */
internal class LogLevelMapITest : JulLogLevelMapTest() {

    init {
        should("use `JulBackendFactory`") {
            val loggerName = this::class.qualifiedName!!
            val platformProvided = Platform.getBackend(loggerName)
            val factoryProvided = JulBackendFactory().create(loggerName)
            platformProvided::class shouldBe factoryProvided::class
        }

        should("use `StdContextDataProvider`") {
            val provider = Platform.getContextDataProvider()
            provider::class shouldBe StdContextDataProvider::class
        }
    }
}
