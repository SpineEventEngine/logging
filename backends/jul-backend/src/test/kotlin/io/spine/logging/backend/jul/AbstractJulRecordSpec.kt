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

package io.spine.logging.backend.jul

import io.spine.logging.backend.jul.given.StubJulRecord
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests for [AbstractJulRecord].
 *
 * @see <a href="https://rb.gy/ifbj5">Original Java code</a> for historical context.
 */
@DisplayName("`AbstractJulRecord` should")
internal class AbstractJulRecordSpec {

    private val literal = "Hello %s"
    private val argument = "World"
    private val expectedMessage = "Copied: Hello World"

    @Test
    fun `cache the returned message`() {
        val record = StubJulRecord(literal, argument)
        val message = record.message
        message shouldBe expectedMessage
        record.message shouldBeSameInstanceAs message
    }

    @Test
    fun `override the initially supplied message`() {
        val record = StubJulRecord(literal, argument)
        record.message shouldBe expectedMessage
        val overriddenMessage = "Custom"
        record.message = overriddenMessage
        record.message shouldBe overriddenMessage
        record.message shouldBeSameInstanceAs overriddenMessage
        record.parameters.shouldBeEmpty()
    }
}
