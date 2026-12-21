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

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeSameInstanceAs
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

/**
 * Tests for extensions of `Any?` declared in the `AnyExts.kt` file.
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/test/java/com/google/common/flogger/backend/MessageUtilsTest.java">
 *   Original Java code</a> for historical context.
 */
@DisplayName("`Any?` extensions should")
internal class AnyExtsSpec {

    @Nested inner class
    `safely convert to string` {

        @Test
        fun `literals and arrays`() {
            "Hello World".safeToString() shouldBeSameInstanceAs "Hello World"
            10.safeToString() shouldBe "10"
            false.safeToString() shouldBe "false"

            // Not what you would normally get from `Any.toString()` ...
            arrayOf("Foo", "Bar").safeToString() shouldBe "[Foo, Bar]"
            arrayOf(1, 2, 3).safeToString() shouldBe "[1, 2, 3]"
            null.safeToString() shouldBe "null"
        }

        @Test
        fun `objects that throw on 'toString()'`() {
            val any = object {
                override fun toString(): String = throw IllegalArgumentException("Badness")
            }
            any.safeToString() shouldContain "java.lang.IllegalArgumentException: Badness"
        }
    }
}
