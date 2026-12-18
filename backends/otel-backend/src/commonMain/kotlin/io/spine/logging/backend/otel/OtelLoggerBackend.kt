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
import io.opentelemetry.kotlin.logging.Logger
import io.opentelemetry.kotlin.logging.SeverityNumber
import io.spine.logging.Level
import io.spine.logging.LogContext
import io.spine.logging.backend.LogData
import io.spine.logging.backend.LoggerBackend
import io.spine.logging.backend.MetadataProcessor
import io.spine.logging.backend.Platform
import io.spine.logging.backend.SimpleMessageFormatter

/**
 * A [LoggerBackend] that emits Spine log statements as OpenTelemetry log records.
 *
 * Each [LogData] is mapped onto a single [Logger.emit] call:
 *
 * - the rendered message (without the `[CONTEXT …]` suffix) becomes the body;
 * - the [Level] becomes the [SeverityNumber] (see [toSeverityNumber]) and the
 *   severity text;
 * - the throwable carried by [LogContext.Key.LOG_CAUSE] becomes the exception;
 * - the timestamp is passed through as epoch nanoseconds;
 * - the log site and the merged scope/log-site metadata become attributes
 *   (see [putLogSite] and [putMetadata]).
 *
 * The active OpenTelemetry [Context][io.opentelemetry.kotlin.context.Context] is
 * left implicit (`context = null`), so the SDK stamps the current span's
 * trace and span identifiers onto the record.
 *
 * The underlying OpenTelemetry [Logger] is resolved from [OtelBackendSettings] on
 * every call rather than captured once. The platform caches a backend per logging
 * class, so a backend may be created (for example, when a class first logs) before
 * the application installs the SDK via [OtelBackendSettings.use]; resolving lazily
 * lets such a backend pick up the instance once it is installed, and also lets it
 * follow a later replacement (for example, the bootstrap restoring the no-op
 * instance on shutdown).
 *
 * @param scopeName The instrumentation scope name (the logging class name with `$`
 *   replaced by `.`), used both as the SPI [loggerName] and as the OpenTelemetry
 *   logger name.
 */
internal class OtelLoggerBackend(
    private val scopeName: String,
) : LoggerBackend() {

    override val loggerName: String
        get() = scopeName

    /**
     * The OpenTelemetry logger, resolved from the currently installed instance.
     *
     * It is read on every access rather than captured once, so that installing or
     * replacing the `OpenTelemetry` instance via [OtelBackendSettings] after this
     * backend was created (the platform caches a backend per logging class) takes
     * effect for subsequent records. The provider caches loggers by name, so the
     * lookup is cheap.
     */
    private val logger: Logger
        get() = OtelBackendSettings.current().loggerProvider.getLogger(scopeName)

    override fun isLoggable(level: Level): Boolean =
        logger.enabled(severityNumber = level.toSeverityNumber())

    override fun log(data: LogData) {
        val metadata = MetadataProcessor.forScopeAndLogSite(
            Platform.getInjectedMetadata(),
            data.metadata
        )
        val cause = metadata.getSingleValue(LogContext.Key.LOG_CAUSE)
        val eventName = metadata.getSingleValue(EVENT_NAME)
        logger.emit(
            body = SimpleMessageFormatter.getLiteralLogMessage(data),
            eventName = eventName,
            timestamp = data.timestampNanos,
            severityNumber = data.level.toSeverityNumber(),
            severityText = data.level.name,
            exception = cause,
            attributes = {
                putLogSite(data)
                putMetadata(metadata)
            }
        )
    }

    override fun handleError(error: RuntimeException, badData: LogData) {
        logger.emit(
            body = "Spine logging backend error: ${error.message ?: error}",
            severityNumber = SeverityNumber.ERROR,
            severityText = SeverityNumber.ERROR.name,
            exception = error,
            attributes = {
                setStringAttribute("spine.logging.bad_data", badData.toString())
            }
        )
    }
}
