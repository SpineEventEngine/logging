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
 * A tagging interface to mark implementations that are suitable for use as a key for looking
 * up per log site persistent state.
 *
 * There are no method requirements on this interface, but the instance must have correct
 * `equals()`, `hashCode()` and `toString()` implementations and must be at least as unique
 * as the associated `LogSite` (i.e., two keys created for different log sites must never
 * be equal for proper state management).
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/main/java/com/google/common/flogger/LogSiteKey.java">
 *     Original Java code</a> for historical context.
 */
public interface LogSiteKey
