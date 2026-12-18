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

import given.map.CustomLoggingLevel.ANNOUNCEMENT
import io.kotest.core.spec.style.ShouldSpec
import io.kotest.matchers.shouldBe
import io.spine.logging.Level.Companion.INFO
import io.spine.logging.Level.Companion.WARNING
import io.spine.logging.compareTo
import io.spine.logging.testing.toLevel
import io.spine.logging.testing.toLog4j2

internal class Log4jRecorderSpec: ShouldSpec({

    val anno = ANNOUNCEMENT.toLog4j2()
    val warn = WARNING.toLog4j2()
    val info = INFO.toLog4j2()

    should("use levels converted to Log4j") {
        // In terms of Log4J lesser level means higher barrier for log records.
        // Therefore, the custom level of `ANNOUNCEMENT` defined in JUL terms as being
        // higher than `WARNING` should be less than `INFO` and `WARNING` when
        // converted to Log4J.
        (anno <= info) shouldBe true
        (anno <= warn) shouldBe true
    }

    should("convert Log4j level to level") {
        val annoBack = anno.toLevel()
        val warnBack = warn.toLevel()
        (annoBack > warnBack) shouldBe true
        (annoBack > warnBack) shouldBe true
    }
})
