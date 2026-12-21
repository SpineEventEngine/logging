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

package io.spine.logging.context

import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.string.shouldNotContain
import io.spine.logging.Level
import io.spine.logging.Logger
import io.spine.logging.LoggingFactory
import io.spine.logging.testing.tapConsole
import kotlin.reflect.KClass

/**
 * Abstract base for testing [Logger] implementations in test suites covering
 * combinations of backends and contexts.
 *
 * @property cls The class for which the [logger] is created.
 *   Must have the [qualified name][KClass.qualifiedName].
 */
public abstract class LoggerTest(
    protected val cls: KClass<*>,
    body: ShouldSpec.() -> Unit = {}
) : ShouldSpec(body) {

    /**
     * The logger under the test, which is created for the [given class][cls].
     */
    protected val logger: Logger = LoggingFactory.forEnclosingClass()

    init {
        @Suppress("LeakingThis")
        should("not log if the `Level.OFF` is set via a map") {
            val map = mapOf(cls.qualifiedName!! to Level.OFF)
            val levelMap = LogLevelMap.create(map)
            val logMessage = "This should not be logged."
            var consoleOutput = ""
            ScopedLoggingContext.getInstance()
                .newContext()
                .withLogLevelMap(levelMap)
                .call {
                    consoleOutput = tapConsole {
                        logger.atError().log {
                            logMessage
                        }
                    }
            }
            consoleOutput shouldNotContain logMessage
        }
    }
}
