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

package io.spine.logging

/**
 * Callback interface to handle additional contextual `Metadata` in log statements.
 *
 * This interface is only intended to be implemented by logger backend classes as part of handling
 * metadata, and should not be used in any general application code, other than to implement
 * the [io.spine.logging.MetadataKey.emit] method in this class.
 */
public fun interface KeyValueHandler {

    /**
     * Handles a single key/value pair of contextual metadata for a log statement.
     */
    public fun handle(key: String, value: Any?)
}
