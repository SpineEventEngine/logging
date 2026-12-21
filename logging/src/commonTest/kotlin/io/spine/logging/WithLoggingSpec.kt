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
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`WithLogging` interface should")
internal class WithLoggingSpec : WithLogging {

    @Test
    fun `provide the same logger associated with a class`() {
        class LoggingClass: WithLogging
        val instance = LoggingClass()
        val usedLogger = instance.logger
        usedLogger shouldNotBe null
        usedLogger shouldBeSameInstanceAs instance.logger
    }

    @Test
    fun `provide shortcut properties for logging level methods of 'Logger'`() {
        (atError is Logger.NoOp) shouldBe false
        (atSevere is Logger.NoOp) shouldBe false
        (atWarning is Logger.NoOp) shouldBe false
        (atInfo is Logger.NoOp) shouldBe false

        // Levels below `INFO`.
        (atConfig is Logger.NoOp) shouldBe true
        (atDebug is Logger.NoOp) shouldBe true
        (atFine is Logger.NoOp) shouldBe true
        (atFiner is Logger.NoOp) shouldBe true
        (atTrace is Logger.NoOp) shouldBe true
        (atFinest is Logger.NoOp) shouldBe true
    }
}

