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

@file:Suppress("RedundantUnitReturnType")

package io.spine.logging

/**
 * Extension function to log the given message.
 */
@Deprecated("Use `log { msg }` instead.", ReplaceWith("log { msg }"))
public fun <API : LoggingApi<API>> LoggingApi<API>.log(msg: String?) {
    log({ msg })
}

/**
 * Extension function for logging a formatted message with a single argument.
 */
@Deprecated("Use `log { msg }` instead.", ReplaceWith("log { msg }"))
public fun <API : LoggingApi<API>> LoggingApi<API>.log(message: String, arg: Any?) {
    log { String.format(message, arg) }
}

/**
 * Extension function for logging a formatted message with two arguments.
 */
@Deprecated("Use `log { msg }` instead.", ReplaceWith("log { msg }"))
public fun <API : LoggingApi<API>> LoggingApi<API>.log(
    message: String,
    arg1: Any?,
    arg2: Any?
) {
    log { String.format(message, arg1, arg2) }
}

/**
 * Extension function for logging a formatted message with three arguments.
 */
@Deprecated("Use `log { msg }` instead.", ReplaceWith("log { msg }"))
public fun <API : LoggingApi<API>> LoggingApi<API>.log(
    message: String,
    arg1: Any?,
    arg2: Any?,
    arg3: Any?
) {
    log { String.format(message, arg1, arg2, arg3) }
}

/**
 * Extension function for logging a formatted message with multiple arguments.
 */
@Deprecated("Use `log { msg }` instead.", ReplaceWith("log { msg }"))
public fun <API : LoggingApi<API>> LoggingApi<API>.logVarargs(message: String, vararg args: Any?) {
    log { String.format(message, *args) }
}
