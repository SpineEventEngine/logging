/*
 * Copyright 2023, The Flogger Authors.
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
import io.spine.logging.LogSiteLookup.callerOf
import io.spine.logging.LogSiteLookup.logSite
import io.spine.logging.MyLogUtil.callerLogSite
import io.spine.logging.MyLogUtil.callerLogSiteWrapped
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests for the utility methods in [LogSite.Companion].
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/test/java/com/google/common/flogger/LogSitesTest.java">
 *     Original Java code</a> for historical context.
 */
@DisplayName("`LogSiteLookup` should")
internal class LogSiteLookupSpec {

    @Test
    fun `return log site for the current line of code`() {
        val outerMethod = "return log site for the current line of code"
        logSite().methodName shouldBe outerMethod
    }

    @Test
    fun `return log site for the caller of the specified class`() {
        val outerMethod = "return log site for the caller of the specified class"
        callerLogSite.methodName shouldBe outerMethod
        callerLogSiteWrapped.methodName shouldBe outerMethod
    }

    @Test
    fun `return 'INVALID' log site if the caller not found`() {
        callerOf(String::class) shouldBe LogSite.Invalid
    }

    @Test
    fun `prohibit calling from non-annotated function`() {
        notAllowedCaller()
    }
}

private object MyLogUtil {

    val callerLogSite: LogSite
        get() = callerOf(MyLogUtil::class)

    val callerLogSiteWrapped: LogSite
        get() = callerLogSite
}

private fun notAllowedCaller(): LogSite {
    return injectedLogSite("foo", "bar", 42, "baz.kt")
}
