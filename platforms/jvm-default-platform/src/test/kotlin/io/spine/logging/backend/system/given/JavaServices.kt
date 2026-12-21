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

package io.spine.logging.backend.system.given

import com.google.auto.service.AutoService
import io.spine.logging.backend.LoggerBackend
import io.spine.logging.backend.BackendFactory
import io.spine.logging.backend.Clock
import io.spine.logging.context.ContextDataProvider
import io.spine.logging.context.ScopedLoggingContext

/**
 * This file contains Java services that are used to test how
 * the default platform picks up the services in the runtime.
 */
@Suppress("unused") // Makes file-level doc renderable.
private val about = ""

/**
 * A stub service for [BackendFactory] that can be loaded
 * by Java's [ServiceLoader][java.util.ServiceLoader].
 */
@AutoService(BackendFactory::class)
internal class StubBackendFactoryService : BackendFactory() {

    override fun create(loggingClass: String): LoggerBackend =
        throw UnsupportedOperationException()

    override fun toString(): String = this::class.qualifiedName!!
}

/**
 * A stub service for [ContextDataProvider] that can be loaded
 * by Java's [ServiceLoader][java.util.ServiceLoader].
 */
@AutoService(ContextDataProvider::class)
internal class StubContextDataProviderService : ContextDataProvider() {

    override fun getContextApiSingleton(): ScopedLoggingContext =
        throw UnsupportedOperationException()

    override fun toString(): String = this::class.qualifiedName!!
}

/**
 * A stub service for [Clock] that can be loaded
 * by Java's [ServiceLoader][java.util.ServiceLoader].
 */
@AutoService(Clock::class)
internal class StubClockService : Clock() {

    override fun getCurrentTimeNanos(): Long =
        throw UnsupportedOperationException()

    override fun toString(): String = this::class.qualifiedName!!
}
