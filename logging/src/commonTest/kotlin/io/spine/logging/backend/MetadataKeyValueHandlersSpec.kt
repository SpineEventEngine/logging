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

package io.spine.logging.backend

import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.spine.logging.backend.MetadataKeyValueHandlers.getDefaultHandler
import io.spine.logging.backend.MetadataKeyValueHandlers.getDefaultRepeatedValueHandler
import io.spine.logging.backend.MetadataKeyValueHandlers.getDefaultValueHandler
import io.spine.logging.MemoizingKvHandler
import io.spine.logging.given.iterate
import io.spine.logging.MetadataKey
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests for [MetadataKeyValueHandlers].
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/test/java/com/google/common/flogger/backend/MetadataKeyValueHandlersTest.java">
 *     Original Java code</a> for historical context.
 */
@DisplayName("`MetadataKeyValueHandlers` should")
internal class MetadataKeyValueHandlersSpec {

    companion object {
        private val single = MetadataKey.single<Any>("single")
        private val repeated = MetadataKey.repeated<Any>("repeated")
        private val ignored = MetadataKey.single<Any>("ignored")
    }

    @Test
    fun `provide a handler for singleton values`() {
        val keyValueHandler = MemoizingKvHandler()
        val metadataHandler = getDefaultValueHandler()
        metadataHandler.handle(single, "value", keyValueHandler)
        keyValueHandler.entries shouldContainExactly listOf("single=value")
    }

    @Test
    fun `provide a handler for repeated values`() {
        val keyValueHandler = MemoizingKvHandler()
        val metadataHandler = getDefaultRepeatedValueHandler()

        metadataHandler.handle(repeated, iterate("foo", "bar"), keyValueHandler)

        val expected = listOf("repeated=foo", "repeated=bar")
        keyValueHandler.entries shouldContainExactlyInAnyOrder expected
    }

    @Test
    fun `provide a handler that ignores the given keys`() {
        val keyValueHandler = MemoizingKvHandler()
        val metadataHandler = getDefaultHandler(setOf(ignored))

        metadataHandler.handle(single, "foo", keyValueHandler)
        metadataHandler.handle(ignored, "ignored", keyValueHandler)
        metadataHandler.handleRepeated(repeated, iterate("bar", "baz"), keyValueHandler)

        val expected = listOf("single=foo", "repeated=bar", "repeated=baz")
        keyValueHandler.entries shouldContainExactlyInAnyOrder expected
    }
}
