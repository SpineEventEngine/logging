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

package io.spine.logging.util

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.shouldBe
import io.spine.logging.util.Checks.checkMetadataIdentifier
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests for [Checks].
 */
@DisplayName("`Checks` should")
internal class ChecksSpec {

    @Test
    fun `validate metadata identifier`() {
        checkMetadataIdentifier("abc_123") shouldBe "abc_123"
        shouldThrow<IllegalArgumentException> { checkMetadataIdentifier("") }
        shouldThrow<IllegalArgumentException> { checkMetadataIdentifier("_bad") }
        shouldThrow<IllegalArgumentException> { checkMetadataIdentifier("no-dash") }
    }
}
