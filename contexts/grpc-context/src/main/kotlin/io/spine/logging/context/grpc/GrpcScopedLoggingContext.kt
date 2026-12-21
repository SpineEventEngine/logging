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

package io.spine.logging.context.grpc

import io.grpc.Context
import io.spine.logging.MetadataKey
import io.spine.logging.context.ContextMetadata
import io.spine.logging.context.LogLevelMap
import io.spine.logging.context.ScopeType
import io.spine.logging.context.ScopedLoggingContext
import io.spine.logging.context.Tags
import io.spine.logging.util.Checks.checkNotNull

/**
 * A gRPC-based implementation of ScopedLoggingContext.
 */
internal class GrpcScopedLoggingContext(private val provider: GrpcContextDataProvider) :
    ScopedLoggingContext() {

    override fun newContext(): Builder = newBuilder(null)

    public override fun newContext(scopeType: ScopeType?): Builder = newBuilder(scopeType)

    private fun newBuilder(scopeType: ScopeType?): Builder = object : Builder() {
        override fun install(): AutoCloseable {
            val newContextData =
                GrpcContextData(GrpcContextDataProvider.currentContext(), scopeType, provider)
            newContextData.run {
                addTags(getTags())
                addMetadata(getMetadata())
                applyLogLevelMap(getLogLevelMap())
            }
            return installContextData(newContextData)
        }
    }

    private companion object {

        private fun installContextData(newContextData: GrpcContextData): AutoCloseable {
            val newGrpcContext =
                Context.current().withValue(GrpcContextDataProvider.getContextKey(), newContextData)
            @Suppress("MustBeClosedChecker")
            val prev = newGrpcContext.attach()
            return AutoCloseable { newGrpcContext.detach(prev) }
        }
    }

    override fun addTags(tags: Tags): Boolean {
        checkNotNull(tags, "tags")
        val context = GrpcContextDataProvider.currentContext()
        if (context != null) {
            context.addTags(tags)
            return true
        }
        return false
    }

    override fun <T : Any> addMetadata(key: MetadataKey<T>, value: T): Boolean {
        val metadata = ContextMetadata.singleton(key, value)
        val context = GrpcContextDataProvider.currentContext()
        if (context != null) {
            context.addMetadata(metadata)
            return true
        }
        return false
    }

    override fun applyLogLevelMap(logLevelMap: LogLevelMap): Boolean {
        checkNotNull(logLevelMap, "log level map")
        val context = GrpcContextDataProvider.currentContext()
        if (context != null) {
            context.applyLogLevelMap(logLevelMap)
            return true
        }
        return false
    }
}
