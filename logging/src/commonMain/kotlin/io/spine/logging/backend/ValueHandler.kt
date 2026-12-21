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

import io.spine.logging.MetadataKey

/**
 * API for handling metadata key/value pairs individually.
 *
 * @param T The key/value type.
 * @param C The type of the context passed to the callbacks.
 */
public fun interface ValueHandler<T : Any, C> {

    /**
     * Handles metadata values individually.
     *
     * @param key The metadata key (not necessarily a "singleton" key).
     * @param value The associated metadata value.
     * @param context An arbitrary context object supplied to the process method.
     */
    public fun handle(key: MetadataKey<T>, value: T, context: C)
}
