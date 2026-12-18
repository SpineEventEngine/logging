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

package io.spine.logging.backend.log4j2

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldContainInOrder
import io.kotest.matchers.collections.shouldHaveSingleElement
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.spine.logging.backend.log4j2.ValueQueue.Companion.appendValueToNewQueue
import io.spine.logging.backend.log4j2.ValueQueue.Companion.maybeWrap
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

/**
 * Tests for [ValueQueue].
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/log4j2/src/test/java/com/google/common/flogger/backend/log4j2/ValueQueueTest.java">
 *     Original Java code</a> for historical context.
 */
@DisplayName("`ValueQueue` should")
internal class ValueQueueSpec {

    @Nested
    inner class
    `create a new instance` {

        @Test
        fun `with a value`() {
            val list = listOf(1, 2, 3)
            val queue = appendValueToNewQueue(list)
            queue shouldHaveSingleElement list
        }

        @Test
        fun `with another and existing values`() {
            val existingValue = 1
            val anotherValue = 2
            val queue = maybeWrap(anotherValue, existingValue)
            queue.shouldBeInstanceOf<ValueQueue>()
            queue.shouldContainInOrder(existingValue, anotherValue)
        }

        @Test
        fun `with a value and another queue`() {
            val existingValue = 1
            val anotherValue = 2
            val existingQueue = appendValueToNewQueue(existingValue)
            val queue = maybeWrap(anotherValue, existingQueue)
            queue.shouldBeInstanceOf<ValueQueue>()
            queue.shouldContainInOrder(existingValue, anotherValue)
        }

        @Test
        fun `with a value and a nested queue`() {
            val (rootValue, innerValue, outerValue) = listOf(1, 2, 3)
            val rootQueue = appendValueToNewQueue(rootValue)
            val innerQueue = maybeWrap(innerValue, rootQueue)
            val outerQueue = maybeWrap(outerValue, innerQueue)
            outerQueue.shouldBeInstanceOf<ValueQueue>()
            outerQueue.shouldContainInOrder(rootValue, innerValue, outerValue)
        }
    }

    @Test
    fun `not create a new instance when existing value is 'null'`() {
        val value = 1
        val existingValue = null
        val queue = maybeWrap(value, existingValue)
        queue shouldBeSameInstanceAs value
    }
}
