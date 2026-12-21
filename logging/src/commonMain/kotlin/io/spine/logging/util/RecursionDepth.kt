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

package io.spine.logging.util

import io.spine.annotation.Internal
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext

/**
 * A platform-neutral API for tracking recursion depth of logging operations.
 *
 * The current recursion depth is stored as a `CoroutineContext.Element` which makes it
 * coroutine-friendly while remaining platform-neutral.
 *
 * Use `Platform.getCurrentRecursionDepth()` to query the current depth from the outside
 * of the core logging internals.
 *
 * API Note: This class is an internal detail and must not be used outside the core of
 * the Logging library. Backends that need to know the recursion depth should call
 * `io.spine.logging.backend.Platform.getCurrentRecursionDepth()`.
 */
public class RecursionDepth private constructor() : CoroutineContext.Element, AutoCloseable {

    override val key: CoroutineContext.Key<*> get() = Key

    private var value: Int = 0

    /**
     * Do not call this method directly; use `Platform.getCurrentRecursionDepth()`.
     */
    @Internal
    public fun getValue(): Int = value

    override fun close() {
        if (value > 0) {
            value -= 1
            if (value == 0) {
                // Remove the element from the current context when it reaches zero.
                CurrentContext.set(CurrentContext.get().minusKey(Key))
            }
            return
        }
        error("Mismatched calls to `RecursionDepth`.")
    }

    /**
     * The `CoroutineContext.Key` for managing [RecursionDepth] in a `CoroutineContext`.
     */
    public companion object Key : CoroutineContext.Key<RecursionDepth> {
        /**
         *  Holds the current coroutine context for logging operations.
         *
         * The recursion depth itself is stored inside the context element, not in this holder.
         */
        private object CurrentContext {
            private var holder: CoroutineContext = EmptyCoroutineContext
            fun get(): CoroutineContext = holder
            fun set(ctx: CoroutineContext) {
                holder = ctx
            }
        }

        /**
         * Do not call this method directly; use `Platform.getCurrentRecursionDepth()`.
         */
        @Internal
        @JvmStatic
        public fun getCurrentDepth(): Int = CurrentContext.get()[Key]?.value ?: 0

        /**
         * Do not call this method directly; use `Platform.getCurrentRecursionDepth()`.
         */
        @Internal
        @JvmStatic
        public fun enterLogStatement(): RecursionDepth {
            val ctx = CurrentContext.get()
            val depth = ctx[Key] ?: RecursionDepth()
            depth.value += 1
            if (depth.value == 0) {
                error("`RecursionDepth` with -1 value encountered.")
            }
            CurrentContext.set(ctx + depth)
            return depth
        }

    }

    override fun toString(): String {
        return "RecursionDepth(value=$value)"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null) return false
        if (this::class != other::class) return false

        other as RecursionDepth

        return value == other.value
    }

    override fun hashCode(): Int {
        return value
    }
}
