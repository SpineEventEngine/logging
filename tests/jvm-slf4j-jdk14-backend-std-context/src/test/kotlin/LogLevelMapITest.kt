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

import io.kotest.core.annotation.Ignored
import io.spine.logging.Level
import io.spine.logging.context.BaseLogLevelMapTest
import io.spine.logging.testing.Recorder

/**
 * This is a non-abstract integration test of [LogLevelMap][io.spine.logging.context.LogLevelMap]
 * executed in the project with SLF4J backend and `spine-logging-std-context`.
 * SLF4J uses JDK 1.4 logging (`java.util.logging`, JUL).
 *
 * Please see `build.gradle.kts` of this module for the details.
 */
@Ignored // Until recording for SLF4J is implemented.
@Suppress("unused") // Until SLF4J backend is added.
internal class LogLevelMapITest: BaseLogLevelMapTest() {

    // TODO:2023-10-10:yevhenii.nadtochii: Make this test work when SLF4J backend is added.
    //  See issue: https://github.com/SpineEventEngine/logging/issues/77
    override fun createRecorder(loggerName: String, minLevel: Level): Recorder {
        error("Not implemented.")
    }
}
