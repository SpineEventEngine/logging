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

package io.spine.logging.context.std

import java.util.concurrent.atomic.AtomicReference
import java.util.function.BinaryOperator

/**
 * A reference to a value kept as [AtomicReference] that provides
 * a [merging][mergeFrom] operation.
 */
internal abstract class ScopedReference<T : Any>(initialValue: T?) {

    private val value: AtomicReference<T?>

    init {
        value = AtomicReference(initialValue)
    }

    /**
     * Obtains the current value.
     */
    fun get(): T? = value.get()

    /**
     * Merges the given [delta] into the referenced value.
     *
     * If the current value is `null`, the [delta] becomes the new value.
     * Otherwise, it is [merged][merge] with the current one.
     */
    fun mergeFrom(delta: T?) {
        if (delta != null) {
            var current: T?
            var next: T
            do {
                current = value.get()
                next = current?.let { merge(it, delta) } ?: delta
            } while (!value.compareAndSet(current, next))
        }
    }

    /**
     * Merges the [current] value with the [delta].
     *
     * The implementing functions must have no side effects.
     */
    abstract fun merge(current: T, delta: T): T
}
