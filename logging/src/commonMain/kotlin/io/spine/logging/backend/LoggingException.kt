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

/**
 * An exception thrown when a log statement cannot be emitted correctly.
 *
 * This exception should only be thrown by logger backend implementations
 * that have opted not to handle specific issues.
 *
 * Typically, a logger backend would only throw `LoggingException` in response
 * to issues in **test code** or other debugging environments.
 *
 * In **production code**, the backend should be configured
 * to emit a modified log statement that includes the error information.
 *
 * @see LoggerBackend.handleError
 *
 * @see <br><a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/main/java/com/google/common/flogger/backend/LoggingException.java">
 *      Original Java code</a> for historical context.
 */
public class LoggingException(message: String?) : RuntimeException(message)
