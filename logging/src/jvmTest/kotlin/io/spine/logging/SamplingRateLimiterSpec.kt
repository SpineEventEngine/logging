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

import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.spine.logging.LogContext.Key
import io.spine.logging.RateLimitStatus.Companion.DISALLOW
import io.spine.logging.backend.Metadata
import io.spine.logging.backend.given.FakeMetadata
import io.spine.logging.given.FakeLogSite
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests for [SamplingRateLimiter].
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/test/java/com/google/common/flogger/SamplingRateLimiterTest.java">
 *     Original Java code</a> for historical context.
 */
@DisplayName("`SamplingRateLimiter` should")
internal class SamplingRateLimiterSpec {

    @Test
    fun `ignore an invalid rate limiter`() {
        val metadata: Metadata = FakeMetadata().add(Key.LOG_SAMPLE_EVERY_N, 0)
        SamplingRateLimiter.check(metadata, FakeLogSite.unique()).shouldBeNull()
    }

    @Test
    fun `count pending invocations`() {
        val limiter = SamplingRateLimiter()

        // Initially we are not “pending”, so disallow logging for an “impossible” sample rate.
        limiter.pendingCount.value shouldBe 0
        limiter.sampleOneIn(Int.MAX_VALUE) shouldBe DISALLOW

        repeat(100) {
            limiter.sampleOneIn(5)
        }

        // Statistically we should be pending at least once.
        val pendingCount = limiter.pendingCount.value
        pendingCount shouldBeGreaterThan 0

        // Now we are pending, we allow logging even for an “impossible” sample rate.
        limiter.sampleOneIn(Int.MAX_VALUE) shouldNotBe DISALLOW
        limiter.reset()
        limiter.pendingCount.value shouldBe pendingCount - 1
    }

    @Test
    fun `rate limit`() {
        // Chance is less than one-millionth of 1% that this will fail spuriously.
        var metadata: Metadata = FakeMetadata().add(Key.LOG_SAMPLE_EVERY_N, 2)
        countNSamples(1000, metadata) shouldBeInRange 400..600

        // Expected average is 20 logs out of 1000. Seeing 0 or > 100 is enormously unlikely.
        metadata = FakeMetadata().add(Key.LOG_SAMPLE_EVERY_N, 50)
        countNSamples(1000, metadata) shouldBeInRange 1..100
    }
}

@Suppress("SameParameterValue") // For better readability.
private fun countNSamples(n: Int, metadata: Metadata): Int {
    val logSite = FakeLogSite.unique()
    var sampled = 0

    repeat(n) {
        val status = SamplingRateLimiter.check(metadata, logSite)
        val skipped = RateLimitStatus.checkStatus(status!!, logSite, metadata)
        if (skipped >= 0) {
            sampled++
        }
    }

    return sampled
}
