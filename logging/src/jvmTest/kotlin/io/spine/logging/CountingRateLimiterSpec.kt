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

import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.spine.logging.LogContext.Key
import io.spine.logging.RateLimitStatus.Companion.DISALLOW
import io.spine.logging.backend.given.FakeMetadata
import io.spine.logging.given.FakeLogSite
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

/**
 * Tests for [CountingRateLimiter].
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/test/java/com/google/common/flogger/CountingRateLimiterTest.java">
 *     Original Java code</a> for historical context.
 */
@DisplayName("`CountingRateLimiter` should")
internal class CountingRateLimiterSpec {

    companion object {
        private const val RATE_LIMIT = 3
    }

    @Test
    fun `return 'null' if the corresponding metadata key is not present`() {
        // Not supplying the `LOG_EVERY_N` metadata key ignores rate limiting by returning null.
        val metadata = FakeMetadata()
        val logSite = FakeLogSite.unique()
        CountingRateLimiter.check(metadata, logSite).shouldBeNull()
    }

    @Test
    fun `rate limit`() {
        val metadata = FakeMetadata().add(Key.LOG_EVERY_N, RATE_LIMIT)
        val logSite = FakeLogSite.unique()
        repeat(100) { i ->
            val status = CountingRateLimiter.check(metadata, logSite)
            val skipCount = RateLimitStatus.checkStatus(status!!, logSite, metadata)
            val shouldLog = skipCount != -1
            shouldLog shouldBe (i % 3 == 0)
        }
    }

    @Test
    fun `distinct different log sites`() {
        val metadata = FakeMetadata().add(Key.LOG_EVERY_N, RATE_LIMIT)
        val fooLog = FakeLogSite.unique()
        val barLog = FakeLogSite.unique()
        val allowFoo = CountingRateLimiter.check(metadata, fooLog)
        val allowBar = CountingRateLimiter.check(metadata, barLog)

        allowFoo shouldNotBe allowBar
        CountingRateLimiter.check(metadata, fooLog) shouldBeSameInstanceAs allowFoo
        CountingRateLimiter.check(metadata, barLog) shouldBeSameInstanceAs allowBar

        // `foo` is reset, so it moves into its rate-limiting state, but `bar` stays pending.
        allowFoo!!.reset()
        CountingRateLimiter.check(metadata, fooLog) shouldBeSameInstanceAs DISALLOW
        CountingRateLimiter.check(metadata, barLog) shouldBeSameInstanceAs allowBar

        allowBar!!.reset()
        CountingRateLimiter.check(metadata, fooLog) shouldBeSameInstanceAs DISALLOW
        CountingRateLimiter.check(metadata, barLog) shouldBeSameInstanceAs DISALLOW
    }

    @Test
    fun `increment counter and check the limit`() {
        val limiter = CountingRateLimiter()
        val allowStatus = limiter.incrementAndCheckLogCount(RATE_LIMIT)

        allowStatus shouldNotBe DISALLOW
        limiter.incrementAndCheckLogCount(RATE_LIMIT) shouldBeSameInstanceAs allowStatus
        limiter.incrementAndCheckLogCount(RATE_LIMIT) shouldBeSameInstanceAs allowStatus
        limiter.incrementAndCheckLogCount(RATE_LIMIT) shouldBeSameInstanceAs allowStatus

        // After a reset, we should disallow 2 logs before re-entering the pending state.
        allowStatus.reset()
        limiter.incrementAndCheckLogCount(RATE_LIMIT) shouldBeSameInstanceAs DISALLOW
        limiter.incrementAndCheckLogCount(RATE_LIMIT) shouldBeSameInstanceAs DISALLOW
        limiter.incrementAndCheckLogCount(RATE_LIMIT) shouldBeSameInstanceAs allowStatus
    }
}
