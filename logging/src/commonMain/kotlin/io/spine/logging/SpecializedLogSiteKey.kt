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

/**
 * Used by [LoggingScope] and [LogSiteMap] and in response to
 * "per()" or "perUnique()" (which is an implicitly unbounded scope).
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/main/java/com/google/common/flogger/SpecializedLogSiteKey.java">
 *     Original Java code</a> for historical context.
 */
internal class SpecializedLogSiteKey private constructor(
    private val delegate: LogSiteKey,
    private val qualifier: Any
) : LogSiteKey {

    companion object {

        @JvmStatic
        public fun of(key: LogSiteKey, qualifier: Any): LogSiteKey =
            SpecializedLogSiteKey(key, qualifier)
    }

    // Equals is dependent on the order in which specialization occurred, even though
    // conceptually it needn't be.
    override fun equals(other: Any?): Boolean {
        if (other !is SpecializedLogSiteKey) {
            return false
        }
        return delegate == other.delegate && qualifier == other.qualifier
    }

    override fun hashCode(): Int {
        // Use XOR (which is symmetric) so hash codes are not dependent on specialization order.
        return delegate.hashCode() xor qualifier.hashCode()
    }

    override fun toString(): String =
        "SpecializedLogSiteKey{ delegate='$delegate', qualifier='$qualifier' }"
}
