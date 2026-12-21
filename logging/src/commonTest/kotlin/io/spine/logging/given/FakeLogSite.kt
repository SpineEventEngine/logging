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

package io.spine.logging.given

import io.spine.logging.LogSite
import kotlinx.atomicfu.atomic

/**
 * A simplified implementation of [io.spine.logging.LogSite] for testing.
 *
 * @see <a href="http://rb.gy/wal1a">Original Java code</a> for historical context.
 */
internal class FakeLogSite(
    override val className: String,
    override val methodName: String,
    override val lineNumber: Int,
    private val sourcePath: String?
) : LogSite() {

    override val fileName: String? = sourcePath

    companion object {
        private const val LOGGING_CLASS = "com.example.ClassName"
        private const val SOURCE_FILE = "com/example/ClassName.java"
        private const val LINE_NUMBER = 124

        private val uid = atomic(0)
        private fun uniqueMethod(): String = "doAct" + uid.incrementAndGet()

        /**
         * Creates a unique instance to be used as a key
         * when testing shared static maps.
         */
        fun unique() = FakeLogSite(LOGGING_CLASS, uniqueMethod(), LINE_NUMBER, SOURCE_FILE)
    }

    override fun equals(other: Any?): Boolean {
        if (other !is FakeLogSite) {
            return false
        }
        return className == other.className &&
                methodName == other.methodName &&
                lineNumber == other.lineNumber &&
                sourcePath == other.sourcePath
    }

    override fun hashCode(): Int {
        var result = className.hashCode()
        result = 31 * result + methodName.hashCode()
        result = 31 * result + lineNumber
        result = 31 * result + (sourcePath?.hashCode() ?: 0)
        return result
    }
}
