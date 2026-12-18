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

package io.spine.logging.backend.log4j2.given

import io.spine.logging.LogSite
import java.util.Objects

/**
 * A simplified implementation of [LogSite] for testing.
 *
 * @see <a href="http://rb.gy/wal1a">Original Java code</a>
 *   for historical context.
 */
internal class StubLogSite(
    override val className: String,
    override val methodName: String,
    override val lineNumber: Int,
    private val sourcePath: String?
) : LogSite() {

    override val fileName: String? = sourcePath

    override fun equals(other: Any?): Boolean {
        if (other !is StubLogSite) {
            return false
        }
        return className == other.className &&
                methodName == other.methodName &&
                lineNumber == other.lineNumber &&
                sourcePath == other.sourcePath
    }

    override fun hashCode(): Int = Objects.hash(className, methodName, lineNumber, sourcePath)
}
