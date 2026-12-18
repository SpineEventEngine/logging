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

import io.opentelemetry.kotlin.ExperimentalApi
import io.opentelemetry.kotlin.NoopOpenTelemetry
import io.opentelemetry.kotlin.OpenTelemetry

/**
 * Holds the [OpenTelemetry] instance the backend emits log records with.
 *
 * The Spine backend SPI constructs the `OtelBackendFactory` without arguments
 * (via `ServiceLoader` on the JVM), so the instance cannot be supplied through
 * the factory constructor. Instead, the application injects it here once, at
 * startup, before any logging happens:
 *
 * ```
 * OtelBackendSettings.use(createOpenTelemetry { loggerProvider { export { … } } })
 * ```
 *
 * Until [use] is called, the backend emits to [NoopOpenTelemetry] and records
 * are dropped. This is a new convention for Spine backends — no other shipped
 * backend supports programmatic injection — and it mirrors the lazily-resolved,
 * default-then-override shape of the platform's own backend-factory lookup.
 */
public object OtelBackendSettings {

    @Volatile
    private var instance: OpenTelemetry = NoopOpenTelemetry

    /**
     * Sets the [OpenTelemetry] instance the backend will use.
     *
     * Call this once during application startup. The supplied instance is owned
     * by the caller, including its lifecycle and shutdown.
     */
    public fun use(openTelemetry: OpenTelemetry) {
        instance = openTelemetry
    }

    /**
     * Returns the currently configured [OpenTelemetry] instance,
     * or [NoopOpenTelemetry] if none was injected.
     */
    internal fun current(): OpenTelemetry = instance
}
