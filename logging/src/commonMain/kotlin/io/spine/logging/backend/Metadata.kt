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

import io.spine.logging.MetadataKey

/**
 * A sequence of metadata key/value pairs that can be associated to a log statement,
 * either directly via methods in the fluent API, or as part of a scoped logging context.
 *
 * Metadata keys can be "single valued" or "repeating" based on [MetadataKey.canRepeat],
 * but it is permitted for a `Metadata` implementation to retain multiple single valued
 * keys, and in that situation the key at the largest index is the one that should be used.
 *
 * Multiple `Metadata` instances can be merged, in order, to provide a final sequence for
 * a log statement. When `Metadata` instances are merged, the result is just the concatenation
 * of the sequence of key/value pairs, and this is what results in the potential for multiple
 * single valued keys to exist.
 *
 * If the value of a single valued key is required, the [findValue] method should
 * be used to look it up. For all other metadata processing, a [MetadataProcessor]
 * should be created to ensure that scope and log site metadata can be merged correctly.
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/main/java/com/google/common/flogger/backend/Metadata.java">
 *   Original Java code</a> for historical context.
 */
public abstract class Metadata {

    public companion object {

        /**
         * Returns an immutable `Metadata` that has no items.
         */
        @JvmStatic
        public fun empty(): Metadata = EmptyMetadata
    }

    /**
     * Returns the number of key/value pairs for this instance.
     */
    public abstract fun size(): Int

    /**
     * Returns the key for the Nth piece of metadata.
     *
     * @throws IndexOutOfBoundsException if either `n` is negative or `n` is greater than
     *   or equal to `size()`.
     */
    public abstract fun getKey(n: Int): MetadataKey<Any>

    /**
     * Returns the non-null value for the Nth piece of metadata.
     *
     * @throws IndexOutOfBoundsException if either `n` is negative or `n` is greater than
     *  or equal to `size()`.
     */
    public abstract fun getValue(n: Int): Any

    /**
     * Returns the first value for the given single valued metadata key, or null if it does not exist.
     *
     * @throws NullPointerException if `key` is `null`.
     */
    // TODO(dbeaumont): Make this throw an exception for repeated keys.
    public abstract fun <T : Any> findValue(key: MetadataKey<T>): T?
}

/**
 * Implementation of empty metadata as a Kotlin object to optimize class loading.
 * This decoupled approach helps avoid unnecessary class loading, which is especially
 * important for Android applications.
 */
private object EmptyMetadata : Metadata() {
    override fun size(): Int = 0
    override fun getKey(n: Int): MetadataKey<Any> = throw cannotReadFromEmpty()
    override fun getValue(n: Int): Any = throw cannotReadFromEmpty()
    private fun cannotReadFromEmpty(): IndexOutOfBoundsException =
        throw IndexOutOfBoundsException("cannot read from empty metadata")
    override fun <T : Any> findValue(key: MetadataKey<T>): T? = null
}
