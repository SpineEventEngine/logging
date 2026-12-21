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

import io.spine.logging.backend.LogData

/**
 * Runs the given [action], capturing all log data that are passed
 * to the backend by the API.
 *
 * To make this work, please create a logger instance inside of [action].
 * This method captures log data for loggers that are both created and used
 * within the [action].
 *
 * For example:
 *
 * ```
 * val message = "logged text"
 * val logged = captureLogData {
 *     val logger = LoggingFactory.forEnclosingClass()
 *     logger.atInfo().log { message }
 * }
 * check(logged[0].literalArgument == message)
 * ```
 *
 * ### Implementation details
 *
 * `logging-probe-backend` configures [DynamicBackendFactory] for the API.
 * And until [captureLogData] is called, this factory delegates backend
 * creation to the default backend factory.
 *
 * When called, [captureLogData] substitutes the default backend factory
 * with [MemoizingLoggerBackendFactory] (that memoizes log data),
 * executes the given [action], switches back to the default backend factory,
 * and returns the captured log data. Out of this comes a restriction
 * on logger creation within the [action]. If a logger is created outside
 * the [action], its log data will be passed to the default backend because
 * the factory has not been substituted in the moment of a logger creation.
 *
 * The method is inlined to preserve the original log site.
 */
public inline fun captureLogData(action: () -> Unit): List<LogData> {
    val memoizingBackends = MemoizingLoggerBackendFactory()
    val memoizingFactory = MemoizingBackendFactory(memoizingBackends)

    // Runs the given action with a substituted backend factory.
    withBackendFactory(memoizingFactory, action)

    // Makes sure `action` has created at least one logger inside the `action`.
    // Otherwise, calling of this method is doubtful.
    check(memoizingFactory.createdBackends.isNotEmpty()) {
        "Zero backends were created where at least one was expected."
    }

    // Several loggers could have been created within the `action`.
    // Each logger spawns its own instance of a backend.
    val loggedFromAllBackends = memoizingFactory.createdBackends.flatMap { it.logged }
    return loggedFromAllBackends
}

/**
 * Sets the given backend [factory], and runs the given [action].
 *
 * After [action] is performed, the default backend factory is restored.
 *
 * This method is public because it is inlined.
 */
public inline fun withBackendFactory(factory: TypedBackendFactory<*>, action: () -> Unit) {
    DynamicBackendFactory.delegate(factory)
    action()
    DynamicBackendFactory.reset()
}
