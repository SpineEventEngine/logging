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

import io.spine.logging.KeyValueHandler
import io.spine.logging.MetadataKey

/**
 * A helper class providing the default callbacks and handlers for processing
 * metadata as key/value pairs.
 *
 * It is expected that most text-based logger backends will format unknown metadata
 * using the handlers from this class.
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/main/java/com/google/common/flogger/backend/MetadataKeyValueHandlers.java">
 *   Original Java code</a> for historical context.
 */
public object MetadataKeyValueHandlers {

    private val EMIT_METADATA = ValueHandler<Any, KeyValueHandler> { key, value, handler ->
        key.safeEmit(value, handler)
    }

    private val EMIT_REPEATED_METADATA =
        RepeatedValueHandler<Any, KeyValueHandler> { key, values, handler ->
            key.safeEmitRepeated(values, handler)
        }

    /**
     * Returns a singleton value handler that dispatches metadata to a [KeyValueHandler].
     */
    @JvmStatic
    public fun getDefaultValueHandler(): ValueHandler<Any, KeyValueHandler> =
        EMIT_METADATA

    /**
     * Returns a singleton value handler that dispatches metadata to a [KeyValueHandler].
     */
    @JvmStatic
    public fun getDefaultRepeatedValueHandler(): RepeatedValueHandler<Any, KeyValueHandler> =
        EMIT_REPEATED_METADATA

    /**
     * Returns a new [MetadataHandler.Builder] that handles all non-ignored
     * metadata keys by dispatching their values to the key itself.
     *
     * This is convenient for generic metadata processing when used in conjunction with
     * something like [KeyValueFormatter].
     *
     * The returned builder can be built immediately or customized further to handle some keys
     * specially (e.g., allowing keys/values to modify logging behaviour).
     *
     * @return a builder configured with the default key/value handlers and ignored keys.
     */
    @JvmStatic
    public fun getDefaultBuilder(
        ignored: Set<MetadataKey<*>>
    ): MetadataHandler.Builder<KeyValueHandler> =
        MetadataHandler.builder(getDefaultValueHandler())
            .setDefaultRepeatedHandler(getDefaultRepeatedValueHandler())
            .ignoring(ignored)

    /**
     * Returns a new [MetadataHandler] that handles all non-ignored
     * metadata keys by dispatching their values to the key itself.
     *
     * This is convenient for generic metadata processing when used in
     * conjunction with something like [KeyValueFormatter].
     *
     * @return a handler configured with the default key/value handlers and ignored keys.
     */
    @JvmStatic
    public fun getDefaultHandler(
        ignored: Set<MetadataKey<*>>
    ): MetadataHandler<KeyValueHandler> = getDefaultBuilder(ignored).build()
}
