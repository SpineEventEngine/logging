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

@file:Suppress(
    "ReplaceJavaStaticMethodWithKotlinAnalog" /*
        We want to reference `System.out` and `System.err` directly for the clarity of the tests.
    */
)

import io.kotest.matchers.string.shouldContain
import io.spine.logging.testing.ConsoleTap
import io.spine.logging.testing.tapConsole
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`tapConsole()` should`")
internal class TapConsoleSpec {

    companion object {

        @BeforeAll
        @JvmStatic
        fun redirectStreams() {
            ConsoleTap.install()
        }
    }

    @Test
    fun `intercept printing to the 'System' 'out' stream`() {
        val msg = "Hello, world!"
        val output = tapConsole {
            System.out.println(msg)
        }
        output shouldContain msg
    }

    @Test
    fun `intercept printing to the 'System' 'err' stream`() {
        val msg = "Kaboom!"
        val output = tapConsole {
            System.err.println(msg)
        }
        output shouldContain msg
    }

    @Test
    fun `logging output`() {
        val msg = "What do you call a drunk logger?\nA rum-berjack."
        val logger = java.util.logging.Logger.getLogger(TapConsoleSpec::class.java.name)
        val output = tapConsole {
            logger.info(msg)
        }
        output shouldContain msg
    }
}
