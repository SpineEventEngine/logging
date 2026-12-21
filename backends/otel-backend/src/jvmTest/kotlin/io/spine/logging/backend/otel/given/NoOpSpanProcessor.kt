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

package io.spine.logging.backend.otel.given

import io.opentelemetry.kotlin.ExperimentalApi
import io.opentelemetry.kotlin.context.Context
import io.opentelemetry.kotlin.export.OperationResultCode
import io.opentelemetry.kotlin.tracing.export.SpanProcessor
import io.opentelemetry.kotlin.tracing.model.ReadWriteSpan
import io.opentelemetry.kotlin.tracing.model.ReadableSpan

/**
 * A [SpanProcessor] that does nothing, used only to obtain a real SDK tracer
 * (which assigns valid span contexts) in trace-correlation tests.
 */
internal class NoOpSpanProcessor : SpanProcessor {

    override fun onStart(span: ReadWriteSpan, parentContext: Context): Unit = Unit

    override fun onEnding(span: ReadWriteSpan): Unit = Unit

    override fun onEnd(span: ReadableSpan): Unit = Unit

    override fun isStartRequired(): Boolean = false

    override fun isEndRequired(): Boolean = false

    override suspend fun forceFlush(): OperationResultCode = OperationResultCode.Success

    override suspend fun shutdown(): OperationResultCode = OperationResultCode.Success
}
