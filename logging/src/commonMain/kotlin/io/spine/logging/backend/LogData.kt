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

package io.spine.logging.backend

import io.spine.logging.Level
import io.spine.logging.LogSite

/**
 * A backend API for determining metadata associated with a log statement.
 *
 * Some metadata is expected to be available for all log statements (such as the log level or a
 * timestamp) whereas other data is optional (class/method name for example).
 *
 * As well as providing the common logging metadata, customized loggers can choose to add arbitrary
 * key/value pairs to the log data. It is up to each logging backend implementation to decide how
 * it interprets this data using the hierarchical key.
 *
 * @see Metadata
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/main/java/com/google/common/flogger/backend/LogData.java">
 *      Original Java code</a> for historical context.
 */
public interface LogData {

    /**
     * The log level for the current log statement.
     */
    public val level: Level

    /**
     * A nanosecond timestamp for the current log statement.
     */
    public val timestampNanos: Long

    /**
     * The logger name (which is usually a canonicalized class name) or `null`
     * if not given.
     */
    public val loggerName: String?

    /**
     * Returns the log site data for the current log statement.
     *
     * @throws IllegalStateException
     *   if called prior to the [io.spine.logging.LogContext.postProcess] function being called.
     */
    public val logSite: LogSite

    /**
     * Returns any additional metadata for this log statement.
     *
     * If no additional metadata is present, the immutable empty metadata instance is returned.
     *
     * #### IMPORTANT: Log site locality
     *
     * The returned instance is restricted to metadata added at the log site, and will
     * not include any scoped metadata to be applied to the log statement.
     *
     * To process combined log site and scoped metadata, obtain or create a [io.spine.logging.backend.MetadataProcessor].
     */
    public val metadata: Metadata

    /**
     * Returns whether this log statement should be emitted regardless of its log
     * level or any other properties.
     *
     * This allows extensions of `LogContext` or `LoggingBackend` that implement
     * additional filtering or rate-limiting fluent methods to easily check whether
     * a log statement was forced.
     *
     * Forced log statements should behave exactly as if none of the filtering or
     * rate-limiting occurred, including argument validity checks.
     *
     * Thus, the idiomatic use of `wasForced` is:
     *
     * ```kotlin
     * fun someFilteringMethod(value: Int): API {
     *   if (wasForced()) {
     *     return api()
     *   }
     *   if (value < 0) {
     *     throw IllegalArgumentException("Bad things ...")
     *   }
     *   // rest of method...
     * }
     * ```
     * Checking for forced log statements before checking the validity of arguments provides a
     * last-resort means to mitigate cases in which syntactically incorrect log statements are only
     * discovered when they are enabled.
     */
    public fun wasForced(): Boolean

    /**
     * Returns the single argument to be logged directly.
     */
    public val literalArgument: Any?
}
