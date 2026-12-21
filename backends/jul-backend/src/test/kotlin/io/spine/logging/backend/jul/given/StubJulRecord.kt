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

package io.spine.logging.backend.jul.given

import io.spine.logging.backend.jul.AbstractJulRecord
import io.spine.logging.backend.LogData
import io.spine.logging.backend.LogMessageFormatter
import io.spine.logging.backend.Metadata
import io.spine.logging.backend.MetadataProcessor
import io.spine.logging.backend.SimpleMessageFormatter

/**
 * An instantiatable [AbstractJulRecord].
 *
 * It uses its own formatter to make sure the abstract methods are indeed called when expected.
 */
@Suppress("serial") // Serial number is not needed.
internal class StubJulRecord(message: String, vararg args: Any?) :
    AbstractJulRecord(StubLogData(String.format(message, *args)), Metadata.empty()) {

    private val formatter = StubFormatter()

    override fun getLogMessageFormatter(): LogMessageFormatter = formatter
}

private class StubFormatter : LogMessageFormatter() {

    private val defaultFormatter = SimpleMessageFormatter.getDefaultFormatter()

    override fun append(
        logData: LogData,
        metadata: MetadataProcessor,
        buffer: StringBuilder
    ): StringBuilder {
        buffer.append("Appended: ")
        defaultFormatter.append(logData, metadata, buffer)
        return buffer
    }

    override fun format(logData: LogData, metadata: MetadataProcessor): String =
        "Copied: " + defaultFormatter.format(logData, metadata)
}
