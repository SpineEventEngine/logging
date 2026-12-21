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
import io.opentelemetry.kotlin.logging.export.LogRecordProcessor
import io.opentelemetry.kotlin.logging.model.ReadWriteLogRecord
import io.opentelemetry.kotlin.logging.model.ReadableLogRecord
import java.util.Collections.synchronizedList

/**
 * A [LogRecordProcessor] that records every emitted log record in memory,
 * for assertions in tests.
 */
internal class RecordingLogRecordProcessor : LogRecordProcessor {

    private val recorded: MutableList<ReadableLogRecord> = synchronizedList(mutableListOf())

    /**
     * An immutable snapshot of the records emitted so far.
     */
    val records: List<ReadableLogRecord>
        get() = synchronized(recorded) { recorded.toList() }

    override fun onEmit(log: ReadWriteLogRecord, context: Context) {
        recorded.add(log)
    }

    override suspend fun forceFlush(): OperationResultCode = OperationResultCode.Success

    override suspend fun shutdown(): OperationResultCode = OperationResultCode.Success
}
