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

package io.spine.logging.backend.log4j2.given

import com.google.errorprone.annotations.CanIgnoreReturnValue
import io.spine.logging.MetadataKey
import io.spine.logging.backend.Metadata

/**
 * A mutable [Metadata] implementation for testing logging backends
 * and other log handling code.
 *
 * @see <a href="http://rb.gy/h75mb">Original Java code</a> for historical context.
 */
internal class StubMetadata : Metadata() {

    private class KeyValuePair<T : Any>(val key: MetadataKey<T>, val value: T)

    private val entries = mutableListOf<KeyValuePair<*>>()

    /**
     * Adds a key/value pair to this [Metadata].
     */
    @CanIgnoreReturnValue
    fun <T : Any> add(key: MetadataKey<T>, value: T): StubMetadata {
        entries.add(KeyValuePair(key, value))
        return this
    }

    override fun size(): Int = entries.size

    @Suppress("UNCHECKED_CAST")
    override fun getKey(n: Int): MetadataKey<Any> = entries[n].key as MetadataKey<Any>

    override fun getValue(n: Int): Any = entries[n].value

    override fun <T : Any> findValue(key: MetadataKey<T>): T? {
        val entry = entries.firstOrNull { it.key == key }
        val casted = key.cast(entry?.value) // It is safe to pass `null` here.
        return casted
    }
}
