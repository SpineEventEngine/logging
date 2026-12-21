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

package io.spine.logging.context

import io.spine.logging.MetadataKey
import io.spine.logging.StackSize
import io.spine.logging.WithLogging
import kotlinx.atomicfu.atomic

/**
 * Fallback context data provider used when no other implementations are available for a platform.
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/main/java/com/google/common/flogger/context/NoOpContextDataProvider.java">
 *   Original Java code</a> for historical context.
 */
internal class NoOpContextDataProvider private constructor() : ContextDataProvider() {

    private val noOpContext = NoOpScopedLoggingContext()

    override fun getContextApiSingleton(): ScopedLoggingContext = noOpContext
    override fun toString(): String = "No-op Provider"

    companion object {

        /**
         * Returns a singleton "no op" instance of the context data provider
         * API that logs a warning if used in code that attempts to set context
         * information or modify scopes.
         *
         * This is intended for use by platform implementations in cases
         * where no context is configured.
         */
        @get:JvmName("getNoOpInstance")
        @JvmStatic
        val noOpInstance by lazy {
            NoOpContextDataProvider()
        }
    }
}

private class NoOpScopedLoggingContext : ScopedLoggingContext(), AutoCloseable {

    // Since the ContextDataProvider class is loaded during Platform initialization, we must be very
    // careful to avoid any attempt to obtain a logger instance until we can be sure logging config
    // is complete.
    private object LazyLogger : WithLogging

    private val haveWarned = atomic(false)

    private fun logWarningOnceOnly() {
        if (haveWarned.compareAndSet(expect = false, update = true)) {
            val defaultPlatform = "io.spine.logging.backend.system.DefaultPlatform"
            LazyLogger.logger
                .atWarning()
                .withStackTrace(StackSize.SMALL)
                .log {
                    """
                    Scoped logging contexts are disabled; no context data provider was installed.
                    To enable scoped logging contexts in your application, see the site-specific
                    `Platform` class used to configure logging behaviour.
                    Default `Platform`: `$defaultPlatform`.
                    """.trimIndent()
                }
        }
    }

    override fun newContext(): Builder {

        return object : Builder() {
            override fun install(): AutoCloseable {
                logWarningOnceOnly()
                return this@NoOpScopedLoggingContext
            }
        }
    }

    override fun newContext(scopeType: ScopeType?): Builder =
        // Ignore scope bindings when there's no way to propagate them.
        newContext()

    override fun addTags(tags: Tags): Boolean {
        logWarningOnceOnly()
        // Superclass methods still do argument checking, which is important for consistent behaviour.
        return super.addTags(tags)
    }

    override fun <T : Any> addMetadata(key: MetadataKey<T>, value: T): Boolean {
        logWarningOnceOnly()
        return super.addMetadata(key, value)
    }

    override fun applyLogLevelMap(logLevelMap: LogLevelMap): Boolean {
        logWarningOnceOnly()
        return super.applyLogLevelMap(logLevelMap)
    }

    override fun close() = Unit
    override fun isNoOp(): Boolean = true
}
