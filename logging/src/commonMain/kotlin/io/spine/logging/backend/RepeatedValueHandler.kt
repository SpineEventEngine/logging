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
 * API for handling repeated metadata key/values in a single callback.
 *
 * @param T The key/value type.
 * @param C The type of the context passed to the callbacks.
 */
public fun interface RepeatedValueHandler<T : Any, C> {

    /**
     * Handles all repeated metadata values for a given key.
     *
     * @param key The repeatable metadata key for which this handler was registered,
     *        or an unknown key if this is the default handler.
     * @param values A lightweight iterator over all values associated with the key.
     *        Note that this instance is read-only and must not be held beyond
     *        the scope of this callback.
     * @param context An arbitrary context object supplied to the process method.
     */
    public fun handle(key: MetadataKey<T>, values: Iterator<T>, context: C)
}
