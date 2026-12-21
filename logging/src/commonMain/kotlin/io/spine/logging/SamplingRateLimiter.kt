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

import com.google.errorprone.annotations.ThreadSafe
import io.spine.logging.LogContext.Key.LOG_SAMPLE_EVERY_N
import io.spine.logging.backend.Metadata
import kotlinx.atomicfu.atomic
import kotlin.random.Random

/**
 * Rate limiter to support `onAverageEvery(N)` functionality.
 *
 * Instances of this class are created for each unique [io.spine.logging.LogSiteKey] for which
 * rate limiting via the `LOG_SAMPLE_EVERY_N` metadata key is required.
 * This class implements [RateLimitStatus] as a mechanism for resetting its own state.
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/main/java/com/google/common/flogger/SamplingRateLimiter.java">
 *       Original Java code</a> for historical context.
 */
@ThreadSafe
internal class SamplingRateLimiter : RateLimitStatus() {

    internal val pendingCount = atomic(0)

    /**
     * Always "roll the dice" and adjust the count if necessary (even if we were already pending).
     * This means that in the long run we will account for every time we roll a zero, and the
     * number of logs will end up statistically close to 1-in-N (even if at times they can be
     * "bursty" due to the action of other rate limiting mechanisms).
     */
    internal fun sampleOneIn(rateLimitCount: Int): RateLimitStatus {
        val pending = if (random.nextInt(rateLimitCount) == 0) {
            pendingCount.incrementAndGet()
        } else {
            val currentValue by pendingCount
            currentValue
        }
        return if (pending > 0) {
            this
        } else {
            DISALLOW
        }
    }

    override fun reset() {
        pendingCount.decrementAndGet()
    }

    companion object {

        private val map = object : LogSiteMap<SamplingRateLimiter>() {
            override fun initialValue(): SamplingRateLimiter = SamplingRateLimiter()
        }

        private val random: Random = Random.Default

        @JvmStatic
        fun check(metadata: Metadata, logSiteKey: LogSiteKey): RateLimitStatus? {
            val rateLimitCount = metadata.findValue(LOG_SAMPLE_EVERY_N)
            if (rateLimitCount == null || rateLimitCount <= 0) {
                // Without valid rate limiter specific metadata, this limiter has no effect.
                return null
            }
            return map[logSiteKey, metadata].sampleOneIn(rateLimitCount)
        }
    }
}
