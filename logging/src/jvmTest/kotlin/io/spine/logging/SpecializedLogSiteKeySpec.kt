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

package io.spine.logging.jvm

import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.spine.logging.SpecializedLogSiteKey
import io.spine.logging.given.FakeLogSite
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests for [io.spine.logging.SpecializedLogSiteKey].
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/test/java/com/google/common/flogger/SpecializedLogSiteKeyTest.java">
 *     Original Java code</a> for historical context.
 */
@DisplayName("`SpecializedLogSiteKey` should")
internal class SpecializedLogSiteKeySpec {

    @Test
    fun `provide equality check`() {
        val logSite = FakeLogSite("com.google.foo.Foo", "doFoo", 42, "<unused>")
        val fooKey = SpecializedLogSiteKey.of(logSite, "foo")

        val anotherFooKey = SpecializedLogSiteKey.of(logSite, "foo")
        anotherFooKey shouldBe fooKey
        anotherFooKey.hashCode() shouldBe fooKey.hashCode()

        val barKey = SpecializedLogSiteKey.of(logSite, "bar")
        barKey shouldNotBe fooKey
        barKey.hashCode() shouldNotBe fooKey.hashCode()

        val anotherLogSite = FakeLogSite("com.google.foo.Bar", "doOther", 23, "<unused>")
        val oneMoreFooKey = SpecializedLogSiteKey.of(anotherLogSite, "foo")
        oneMoreFooKey shouldNotBe fooKey
        oneMoreFooKey.hashCode() shouldNotBe fooKey.hashCode()
    }

    /**
     * Tests whether initialization order matters on equality check.
     *
     * Conceptually order does not matter, but it is hard to make equals
     * work efficiently and be order invariant. However, having two or more
     * specializations on a key will almost never happen, and even if it does,
     * the metadata preserves order at the log site, so keys should be
     * the same each time.
     *
     * Consider making equality invariant to specialization order if it can be done efficiently.
     */
    @Test
    fun `provide equality check with respect to delegation order`() {
        val logSite = FakeLogSite("com.google.foo.Foo", "doFoo", 42, "<unused>")

        val fooKey = SpecializedLogSiteKey.of(logSite, "foo")
        val barKey = SpecializedLogSiteKey.of(logSite, "bar")

        val fooBarKey = SpecializedLogSiteKey.of(fooKey, "bar")
        val barFooKey = SpecializedLogSiteKey.of(barKey, "foo")

        fooBarKey shouldNotBe barFooKey
    }
}
