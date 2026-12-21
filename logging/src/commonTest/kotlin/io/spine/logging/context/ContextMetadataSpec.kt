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

package io.spine.logging.context

import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.spine.logging.MetadataKey
import io.spine.logging.backend.given.shouldBeEmpty
import io.spine.logging.backend.given.shouldContainInOrder
import io.spine.logging.backend.given.shouldHaveFirstValue
import io.spine.logging.backend.given.shouldHaveSize
import io.spine.logging.backend.given.shouldNotContain
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

/**
 * Tests for [ContextMetadata].
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/test/java/com/google/common/flogger/context/ContextMetadataTest.java">
 *     Original Java code</a> for historical context.
 */
@DisplayName("`ContextMetadata` should")
internal class ContextMetadataSpec {

    companion object {
        private val FOO_KEY = MetadataKey.Companion.single<String>("FOO")
        private val BAR_KEY = MetadataKey.Companion.repeated<String>("BAR")
        private val UNUSED_KEY = MetadataKey.Companion.single<String>("UNUSED")
    }

    @Test
    fun `provide an empty instance`() {
        val metadata = ContextMetadata.empty()
        metadata.shouldBeEmpty()
    }

    @Test
    fun `create a single piece of metadata`() {
        val metadata = ContextMetadata.singleton(FOO_KEY, "foo")
        metadata shouldHaveSize 1
        metadata.shouldContainInOrder(FOO_KEY, "foo")
        metadata shouldNotContain UNUSED_KEY
    }

    @Test
    fun `create a new instance with repeated keys`() {
        val metadata = ContextMetadata.builder()
            .add(FOO_KEY, "one")
            .add(BAR_KEY, "two")
            .add(BAR_KEY, "three")
            .add(FOO_KEY, "four")
            .build()

        metadata shouldHaveSize 4
        metadata.shouldContainInOrder(FOO_KEY, "one", "four")
        metadata.shouldContainInOrder(BAR_KEY, "two", "three")
        metadata shouldNotContain UNUSED_KEY

        // The most recent single keyed value.
        metadata.shouldHaveFirstValue(FOO_KEY, "four")

        assertThrows<IllegalArgumentException> {
            // Throws an exception when a repeated key is treated as single.
            // Remember that `BAR_KEY` is repeated.
            metadata.findValue(BAR_KEY)
        }
    }

    @Nested
    inner class
    `concatenate with` {

        @Test
        fun `another instance`() {
            val first = ContextMetadata.builder()
                .add(FOO_KEY, "one")
                .add(BAR_KEY, "two")
                .build()
            val second = ContextMetadata.builder()
                .add(BAR_KEY, "three")
                .add(FOO_KEY, "four")
                .build()
            val metadata = first.concatenate(second)
            metadata shouldHaveSize 4
            metadata.shouldContainInOrder(FOO_KEY, "one", "four")
            metadata.shouldContainInOrder(BAR_KEY, "two", "three")
        }

        @Test
        fun `an empty instance`() {
            val fooMetadata = ContextMetadata.singleton(FOO_KEY, "foo")
            val emptyMetadata = ContextMetadata.empty()
            emptyMetadata.concatenate(fooMetadata) shouldBeSameInstanceAs fooMetadata
            fooMetadata.concatenate(emptyMetadata) shouldBeSameInstanceAs fooMetadata
        }

        @Test
        fun `the same single key`() {
            val metadata = ContextMetadata.singleton(FOO_KEY, "foo")
                .concatenate(ContextMetadata.singleton(FOO_KEY, "bar"))

            // No reordering, no de-duplication.
            metadata.shouldContainInOrder(FOO_KEY, "foo", "bar")
            metadata shouldHaveSize 2
        }
    }
}
