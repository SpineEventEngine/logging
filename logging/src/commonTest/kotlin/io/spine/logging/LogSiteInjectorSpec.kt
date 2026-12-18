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
import kotlin.reflect.KVisibility
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests for the [LogSiteInjector] annotation.
 */
@DisplayName("`LogSiteInjector` annotation should")
internal class LogSiteInjectorSpec {

    @Test
    fun `be non-public`() {
        val logSiteInjectorClass = LogSiteInjector::class

        // Verify that the annotation is internal (non-public).
        // In Kotlin, internal visibility is the closest equivalent to Java's package-private.
        logSiteInjectorClass.visibility shouldBe KVisibility.INTERNAL
    }
}
