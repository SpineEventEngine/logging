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
 * Provides a scope to a log statement via the [LogContext.per] method.
 *
 * This interface exists to avoid needing to pass specific instances of [LoggingScope]
 * around in user code. The scope provider can look up the correct scope instance for the current
 * thread, and different providers can provide different types of scope.
 * E.g., you can have a provider for "request" scopes, and a provider for "subtask" scopes.
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/main/java/com/google/common/flogger/LoggingScopeProvider.java">
 *     Original Java code</a> for historical context.
 */
public fun interface LoggingScopeProvider {

    /**
     * Returns the current scope (most likely via global or thread-local state) or `null` if
     * there is no current scope.
     */
    public fun getCurrentScope(): LoggingScope?
}
