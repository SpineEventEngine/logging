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

@file:OptIn(ExperimentalApi::class)

package io.spine.logging.backend.otel

import com.google.auto.service.AutoService
import io.opentelemetry.kotlin.ExperimentalApi
import io.spine.logging.backend.BackendFactory
import io.spine.logging.backend.LoggerBackend

/**
 * Creates [OtelLoggerBackend] instances backed by the [OpenTelemetry]
 * [io.opentelemetry.kotlin.logging.Logger] resolved from [OtelBackendSettings].
 *
 * When using `io.spine.logging.backend.system.DefaultPlatform`, this factory is
 * picked up automatically via `ServiceLoader` (registered by `@AutoService`) if
 * it is the only [BackendFactory] on the classpath. To select it explicitly when
 * several backends are present, set the `spine.logging.backend_factory` system
 * property to this class' fully-qualified name.
 *
 * The instrumentation scope name passed to the logger provider is the logging class
 * name converted by the shared `loggerName` convention of [BackendFactory] (`$`
 * replaced by `.`), matching the other Spine Logging backends.
 */
@AutoService(BackendFactory::class)
public class OtelBackendFactory : BackendFactory() {

    override fun create(loggingClass: String): LoggerBackend {
        val name = loggerName(loggingClass)
        return OtelLoggerBackend(name)
    }

    /** Returns a fully-qualified name of this class. */
    override fun toString(): String = javaClass.name
}
