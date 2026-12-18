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

package io.spine.logging.backend.otel.bootstrap

import io.kotest.assertions.throwables.shouldNotThrowAny
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.opentelemetry.kotlin.ExperimentalApi
import io.opentelemetry.kotlin.export.OperationResultCode
import io.opentelemetry.kotlin.export.TelemetryCloseable
import java.net.ServerSocket
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test

@DisplayName("`OtelLogging` should")
internal class OtelLoggingSpec {

    @Test
    fun `resolve the default endpoint when the environment variable is unset`() {
        // `OTEL_EXPORTER_OTLP_ENDPOINT` is not set in the test JVM, so resolution
        // falls back to the default. This is pure logic: no exporter is built and no
        // port is touched.
        OtelLogging.endpointFromEnvironment() shouldBe OtelLogging.DEFAULT_OTLP_HTTP_ENDPOINT
    }

    @Test
    fun `prefer the logs-specific endpoint over the generic one`() {
        val resolved = OtelLogging.endpointFromEnvironment {
            when (it) {
                "OTEL_EXPORTER_OTLP_LOGS_ENDPOINT" -> "http://logs:4318"
                "OTEL_EXPORTER_OTLP_ENDPOINT" -> "http://generic:4318"
                else -> null
            }
        }
        resolved shouldBe "http://logs:4318"
    }

    @Test
    fun `use the generic endpoint when no logs-specific one is set`() {
        val resolved = OtelLogging.endpointFromEnvironment {
            if (it == "OTEL_EXPORTER_OTLP_ENDPOINT") "http://generic:4318" else null
        }
        resolved shouldBe "http://generic:4318"
    }

    @Test
    fun `fall back to the default when no endpoint variable is set`() {
        OtelLogging.endpointFromEnvironment { null } shouldBe OtelLogging.DEFAULT_OTLP_HTTP_ENDPOINT
    }

    @Test
    fun `build, install and shut down an OTLP HTTP pipeline`() {
        shouldNotThrowAny {
            // Aim the exporter at a free local port rather than the well-known 4318:
            // the test must not collide with — or accidentally export into — a real
            // collector or a parallel suite on the standard port. The batch processor
            // exports asynchronously, so construction, installation and shutdown all
            // succeed whether or not anything is listening.
            val installed = OtelLogging.installOtlpHttp("http://localhost:${freePort()}")
            installed.close()
        }
    }

    @Test
    fun `install via the no-arg overload and from the environment`() {
        shouldNotThrowAny {
            // Both resolve to the default endpoint. Nothing is listening and no records are
            // emitted, so this exercises the wiring without exporting anything.
            OtelLogging.installOtlpHttp().close()
            OtelLogging.fromEnvironment().close()
        }
    }

    @Test
    fun `warn when the SDK is not closeable`() {
        val (logger, records) = capturingLogger()
        OtelLogging.reportShutdown(sdk = Any(), result = null, logger = logger)
        records shouldHaveSize 1
        records.first().level shouldBe Level.WARNING
        records.first().message shouldContain "not a TelemetryCloseable"
    }

    @Test
    fun `warn when shutdown reports a failure`() {
        val (logger, records) = capturingLogger()
        OtelLogging.reportShutdown(closeableSdk, OperationResultCode.Failure, logger)
        records shouldHaveSize 1
        records.first().message shouldContain "reported a failure"
    }

    @Test
    fun `stay silent on a successful shutdown`() {
        val (logger, records) = capturingLogger()
        OtelLogging.reportShutdown(closeableSdk, OperationResultCode.Success, logger)
        records shouldHaveSize 0
    }

    /** Returns a currently-free local TCP port. */
    private fun freePort(): Int = ServerSocket(0).use { it.localPort }

    /** A logger that records what it publishes, with parent handlers disabled. */
    private fun capturingLogger(): Pair<Logger, List<LogRecord>> {
        val records = mutableListOf<LogRecord>()
        val logger = Logger.getAnonymousLogger().apply {
            useParentHandlers = false
            addHandler(object : Handler() {
                override fun publish(record: LogRecord) { records += record }
                override fun flush() = Unit
                override fun close() = Unit
            })
        }
        return logger to records
    }

    private companion object {
        /** A minimal `TelemetryCloseable` SDK stub for shutdown-reporting tests. */
        private val closeableSdk = object : TelemetryCloseable {
            override suspend fun forceFlush() = OperationResultCode.Success
            override suspend fun shutdown() = OperationResultCode.Success
        }
    }
}
