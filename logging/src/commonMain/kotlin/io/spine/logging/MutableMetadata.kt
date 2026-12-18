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

import io.spine.logging.backend.Metadata

/**
 * A [io.spine.logging.backend.Metadata] with read/write features.
 */
internal class MutableMetadata : Metadata() {

    private companion object {

        /**
         * The default number of key/value pairs we initially allocate space for when
         * someone adds metadata to this context.
         *
         * Note: As of 10/12 the VM allocates small object arrays very linearly with
         * respect to the number of elements.
         *
         * An array has a 12-byte header with 4 bytes/element for object references.
         * The allocation size is always rounded up to the next 8 bytes, which means we
         * can just pick a small value for the initial size and grow from there without
         * too much waste.
         *
         * For 4 key/value pairs, we will need 8 elements in the array, which will
         * take up 48 bytes `(12 + (8 * 4) = 44`, which when rounded up is 48.
         */
        private const val INITIAL_KEY_VALUE_CAPACITY = 4
    }

    /**
     * The array of key/value pairs to hold any metadata that might
     * be added by the logger or any of the fluent methods on our API.
     *
     * This is an array, so it is as space-efficient as possible.
     */
    private var keyValuePairs: Array<Any?> = arrayOfNulls(2 * INITIAL_KEY_VALUE_CAPACITY)

    /**
     * The number of key/value pairs currently stored in the array.
     */
    private var keyValueCount = 0

    override fun size(): Int = keyValueCount

    @Suppress("UNCHECKED_CAST")
    override fun getKey(n: Int): MetadataKey<Any> {
        if (n >= keyValueCount) {
            throw IndexOutOfBoundsException(n)
        }
        return keyValuePairs[2 * n] as MetadataKey<Any>
    }

    override fun getValue(n: Int): Any {
        if (n >= keyValueCount) {
            throw IndexOutOfBoundsException(n)
        }
        return keyValuePairs[(2 * n) + 1]!!
    }

    private fun indexOf(key: MetadataKey<*>): Int {
        for (index in 0 until keyValueCount) {
            if (keyValuePairs[2 * index] == key) {
                return index
            }
        }
        return -1
    }

    override fun <T : Any> findValue(key: MetadataKey<T>): T? {
        val index = indexOf(key)
        return if (index != -1) key.cast(keyValuePairs[(2 * index) + 1]) else null
    }

    /**
     * Adds the key/value pair to the metadata (growing the internal array as necessary).
     *
     * If the key cannot be repeated, and there is already a value for the key in the metadata,
     * then the existing value is replaced.
     *
     * Otherwise the value is added at the end of the metadata.
     */
    fun <T : Any> addValue(key: MetadataKey<T>, value: T) {
        if (!key.canRepeat()) {
            val index = indexOf(key)
            if (index != -1) {
                keyValuePairs[(2 * index) + 1] = value
                return
            }
        }
        // Check that the array is big enough for one more element.
        if (2 * (keyValueCount + 1) > keyValuePairs.size) {
            // Use doubling here (this code should almost never be hit in normal
            // usage and the total number of items should always stay relatively small.
            // If this resizing algorithm is ever modified, it is vital that the new value
            // is always an even number.
            keyValuePairs = keyValuePairs.copyOf(2 * keyValuePairs.size)
        }
        keyValuePairs[2 * keyValueCount] = key
        keyValuePairs[(2 * keyValueCount) + 1] = value
        keyValueCount += 1
    }

    /**
     * Removes all key/value pairs for a given key.
     */
    @Suppress("NestedBlockDepth")
    fun removeAllValues(key: MetadataKey<*>) {
        val index = indexOf(key)
        if (index >= 0) {
            var dest = 2 * index
            var src = dest + 2
            while (src < (2 * keyValueCount)) {
                val nextKey = keyValuePairs[src]
                if (nextKey != key) {
                    keyValuePairs[dest] = nextKey
                    keyValuePairs[dest + 1] = keyValuePairs[src + 1]
                    dest += 2
                }
                src += 2
            }
            // We know src & dest are +ve and (src > dest), so shifting is safe here.
            keyValueCount -= (src - dest) shr 1
            while (dest < src) {
                keyValuePairs[dest++] = null
            }
        }
    }

    /**
     * Strictly for debugging.
     */
    override fun toString(): String = buildString {
        append("Metadata{")
        for (n in 0 until size()) {
            append(" '")
            append(getKey(n))
            append("': ")
            append(getValue(n))
        }
        append(" }")
    }
}
