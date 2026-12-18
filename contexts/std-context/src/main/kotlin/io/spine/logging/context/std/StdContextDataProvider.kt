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

import io.spine.logging.Level
import io.spine.logging.LoggingScope
import io.spine.logging.backend.Metadata
import io.spine.logging.context.Tags
import io.spine.logging.context.ContextDataProvider
import io.spine.logging.context.ScopeType
import io.spine.logging.context.ScopedLoggingContext

/**
 * A basic implementation of [ContextDataProvider].
 *
 * Loaded via [ServiceLoader][java.util.ServiceLoader] by the logging facade
 * at runtime.
 */
public class StdContextDataProvider: ContextDataProvider() {

    internal companion object {
        @Volatile
        internal var hasLogLevelMap: Boolean = false
    }

    override fun getContextApiSingleton(): ScopedLoggingContext = StdScopedLoggingContext

    override fun shouldForceLogging(
        loggerName: String,
        level: Level,
        isEnabledByLevel: Boolean
    ): Boolean {

        if (!hasLogLevelMap) {
            return false
        }

        return CurrentStdContext.shouldForceLoggingFor(loggerName, level)
    }

    override fun getMappedLevel(loggerName: String): Level? {
        if (!hasLogLevelMap) {
            return null
        }
        return CurrentStdContext.mappedLevelOf(loggerName)
    }

    override fun getTags(): Tags = CurrentStdContext.tags()

    override fun getMetadata(): Metadata = CurrentStdContext.metadata()

    override fun getScope(type: ScopeType): LoggingScope? = CurrentStdContext.lookupScopeFor(type)
}

/**
 * A [ScopedLoggingContext] singleton, which creates [AutoCloseable]
 * based on [StdContextData].
 */
private object StdScopedLoggingContext: ScopedLoggingContext() {

    override fun newContext(): Builder = BuilderImpl(null)

    override fun newContext(scopeType: ScopeType?): Builder = BuilderImpl(scopeType)

    override fun addTags(tags: Tags): Boolean {
        CurrentStdContext.data?.addTags(tags) ?: return false
        return true
    }

    /**
     * A [ScopedLoggingContext.Builder] that creates a new [StdContextData]
     * and installs it.
     */
    class BuilderImpl(private val scopeType: ScopeType?) : Builder() {

        override fun install(): AutoCloseable {
            val newContextData = StdContextData(scopeType)
            newContextData.apply {
                addTags(getTags())
                addMetadata(getMetadata())
                applyLogLevelMap(getLogLevelMap())
            }
            return install(newContextData)
        }

        private fun install(newData: StdContextData): AutoCloseable {
            val previousData = CurrentStdContext.data
            CurrentStdContext.attach(newData)
            return AutoCloseable { CurrentStdContext.attach(previousData) }
        }
    }
}
