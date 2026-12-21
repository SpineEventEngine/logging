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

package io.spine.logging.backend.probe

import io.spine.logging.backend.LoggerBackend

/**
 * A backend factory that stores the created instances of [LoggerBackend].
 *
 * Actual backend creation is performed by the given [delegate].
 *
 * The type is public because it is used in a public inline method.
 */
public class MemoizingBackendFactory<out T : LoggerBackend>(
    private val delegate: TypedBackendFactory<T>
) : TypedBackendFactory<T> {

    private val _createdBackends = mutableListOf<T>()

    /**
     * Returns backend instances that were created by this factory.
     */
    public val createdBackends: List<T> get() = _createdBackends

    override fun create(loggingClassName: String): T =
        delegate.create(loggingClassName).also { _createdBackends.add(it) }
}
