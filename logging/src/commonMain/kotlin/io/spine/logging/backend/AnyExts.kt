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

@file:JvmName("AnyMessages")

package io.spine.logging.backend

/**
 * Extension functions for classes wishing to implement their own log message formatting.
 *
 * None of the functions here are required in a formatter, but they should help solve
 * problems common to log message formatting.
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/main/java/com/google/common/flogger/backend/MessageUtils.java">
 *     Original Java code</a> for historical context.
 */

/**
 * Error message for if `toString()` returns null.
 */
private const val NULL_TO_STRING_MESSAGE = "`toString()` returned `null`"

/**
 * Returns a string representation of the user-supplied value
 * accounting for any possible runtime exceptions.
 *
 * This code will never fail but may return a synthetic error
 * string if exceptions were thrown.
 *
 * @return a best-effort string representation of the given value,
 *   even if exceptions were thrown.
 */
@Suppress("TooGenericExceptionCaught")
public fun Any?.safeToString(): String {
    return try {
        toNonNullString()
    } catch (e: RuntimeException) {
        getErrorString(e)
    }
}

/**
 * Returns a string representation of the user-supplied value.
 *
 * This method should try hard to return a human-readable representation, possibly
 * going beyond the default [toString] representation for some well-defined types.
 *
 * @return a non-null string representation of the given value (possibly `null`).
 */
@Suppress("ReturnCount")
private fun Any?.toNonNullString(): String {
    if (this == null) {
        return "null"
    }
    if (!this.javaClass.isArray) {
        // toString() itself can return `null` and surprisingly
        // "String.valueOf(value)" doesn't handle
        // that, and we want to ensure we never return "null".
        // We also want to distinguish a null
        // value (which is normal) from having toString() return `null` (which is an error).
        val s: String? = this.toString()
        return s ?: formatErrorMessageFor(NULL_TO_STRING_MESSAGE)
    }
    // None of the following methods can return `null` if given a non-null value.
    return when (this) {
        is IntArray -> this.contentToString()
        is LongArray -> this.contentToString()
        is ByteArray -> this.contentToString()
        is CharArray -> this.contentToString()
        is ShortArray -> this.contentToString()
        is FloatArray -> this.contentToString()
        is DoubleArray -> this.contentToString()
        is BooleanArray -> this.contentToString()
        // Non fundamental type array.
        is Array<*> -> this.contentToString()
        else -> this.toString()
    }
}

@Suppress("TooGenericExceptionCaught")
private fun Any?.getErrorString(e: RuntimeException): String {
    val errorMessage = try {
        e.toString()
    } catch (runtimeException: RuntimeException) {
        // Ok, now you're just being silly...
        runtimeException.javaClass.simpleName
    }
    return formatErrorMessageFor(errorMessage)
}

private fun Any?.formatErrorMessageFor(errorMessage: String): String =
    "{${this?.javaClass?.name}@${System.identityHashCode(this)}: $errorMessage}"
