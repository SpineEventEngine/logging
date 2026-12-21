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

import io.spine.annotation.TestOnly
import io.spine.logging.backend.Metadata

/**
 * Provides per log site state for stateful fluent logging operations (e.g. rate limiting).
 *
 * A log site map allows a logging API to efficiently, and safely,
 * retrieve mutable log site state. This state can then be updated
 * according to the current log statement.
 *
 * Note that values held in this map are expected to be mutable and must still
 * be thread-safe themselves (the map protects only from the concurrent lookup,
 * not concurrent modification of the state itself).
 *
 * It is also strongly advised that all implementations of log site state avoid using
 * locking (e.g. "synchronized" data structures) due to the risk of causing not trivial and
 * potentially harmful thread contention bottlenecks during logging.
 *
 * This class is intended only for use by fluent logging APIs (subclasses of [LogContext])
 * and only used in the [LogContext.postProcess] method, which supplies the key
 * appropriate for the current log statement.
 *
 * @param V The value type in the map.
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/main/java/com/google/common/flogger/LogSiteMap.java">
 *         Original Java code</a> for historical context.
 */
public abstract class LogSiteMap<V : Any> {

    private val lock = Any()
    private val map: MutableMap<LogSiteKey, V> = HashMap()

    protected constructor()

    /**
     * Implemented by subclasses to provide a new value for newly added keys.
     *
     * This value is mapped to the key and cannot be replaced, so it is expected
     * to be mutable and must be thread safe. All values in a `LogSiteMap` are
     * expected to be the same type and have the same initial state.
     */
    protected abstract fun initialValue(): V

    /**
     * Tells if the map contains the given [key].
     *
     * This method exists only for testing. Do not make this public.
     */
    @TestOnly
    internal fun contains(key: LogSiteKey): Boolean = synchronized(lock) { map.containsKey(key) }

    /**
     * Returns the mutable, thread-safe, log site state for the given key to be read or updated
     * during the [LogContext.postProcess] method.
     *
     * Note that due to the possibility of log site key specialization, there may be more than
     * one value in the map for any given log site. This is intended and allows for things like
     * per-scope rate limiting.
     */
    @Suppress("ReturnCount")
    public operator fun get(key: LogSiteKey, metadata: Metadata): V {
        var inserted = false
        val result: V = synchronized(lock) {
            val existing = map[key]
            if (existing != null) {
                existing
            } else {
                val created = initialValue()
                map[key] = created
                inserted = true
                created
            }
        }
        if (inserted) {
            // Only the thread that inserted the value adds the removal hook.
            addRemovalHook(key, metadata)
        }
        return result
    }

    @Suppress("LoopWithTooManyJumpStatements")
    private fun addRemovalHook(key: LogSiteKey, metadata: Metadata) {
        var removalHook: (() -> Unit)? = null
        for (i in 0 until metadata.size()) {
            if (LogContext.Key.LOG_SITE_GROUPING_KEY != metadata.getKey(i)) {
                continue
            }
            val groupByKey = metadata.getValue(i)
            if (groupByKey !is LoggingScope) {
                continue
            }
            if (removalHook == null) {
                // Non-static inner class references the outer LogSiteMap.
                removalHook = { synchronized(lock) { map.remove(key) } }
            }
            groupByKey.doOnClose(removalHook)
        }
    }
}
