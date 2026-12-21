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

package io.spine.logging

/**
 * Represents the location of a single log statement.
 *
 * This type is used to identify a particular log statement and provide
 * a linkage between the statement itself and its metadata.
 *
 * For example, the logging [facade][LoggingApi] allows configuring of
 * a logging statement to be emitted only if a specific condition is satisfied.
 * Consider the [LoggingApi.atMostEvery] method, which configures a log statement
 * to perform actual logging no more often than once per the specified period when
 * called multiple times. To achieve this, the facade needs to track
 * previous invocations, and this information is part of metadata that is stored
 * for each statement.
 *
 * Usually, this type is filled from a stack trace until it is injected
 * [manually][LoggingApi.withInjectedLogSite], or the used backend provides
 * its own mechanism to determine a log site.
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/main/java/com/google/common/flogger/LogSite.java">
 *     Original Java code</a> for historical context.
 */
public abstract class LogSite : LogSiteKey {

    /**
     * Full name of the class containing the log statement.
     */
    public abstract val className: String

    /**
     * Name of the method containing the log statement.
     */
    public abstract val methodName: String

    /**
     * The name of the class file containing the log statement (or `null` if not known).
     *
     * The source file name is optional and strictly for debugging purposes.
     */
    public abstract val fileName: String?

    /**
     * Line number of the log statement.
     */
    public abstract val lineNumber: Int

    /**
     * Provides debug information with only the public attributes.
     */
    override fun toString(): String = buildString {
        append("LogSite{ class=")
        append(className)
        append(", method=")
        append(methodName)
        append(", line=")
        append(lineNumber)
        fileName?.let { append(", file=").append(it) }
        append(" }")
    }

    public companion object {
        /**
         * A value used for line numbers when the true information is not available.
         */
        public const val UNKNOWN_LINE: Int = 0
    }

    /**
     * A singleton instance used to indicate that valid log site information
     * cannot be determined.
     *
     * If a log statement ends up with invalid log site information, then any
     * fluent logging methods, which rely on being able to look up site-specific
     * metadata will be disabled and essentially become “no-op.”
     */
    public object Invalid : LogSite() {
        override val className: String = "<unknown class>"
        override val methodName: String = "<unknown method>"
        override val fileName: String? = null
        override val lineNumber: Int = UNKNOWN_LINE
    }
}
