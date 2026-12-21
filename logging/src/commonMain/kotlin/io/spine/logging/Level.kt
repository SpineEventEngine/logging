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
 * Level of logging in an application.
 *
 * Implemented as a data class rather than an enum to allow for custom logging level values.
 * Please see the companion object for the standard levels.
 *
 * ## Adding custom levels
 *
 * Adding a custom logging level could be done like this:
 *
 * ```kotlin
 * public object MyLoggingLevels {
 *    public val NOTICE: Level = Level("NOTICE", 850)
 *    ...
 * }
 * ```
 * You may also want to add an extension function for the [Logger] class to
 * use the new level:
 * ```
 * public fun <API: LoggingApi<API>> Logger<API>.atNotice(): API = at(MyLoggingLevels.NOTICE)
 * ```
 * If the new logging level needs to be converted to a level of the underlying logging backend,
 * a [LevelConverter] must be [registered][LevelConverter.register] prior to
 * performing the [conversion][LevelConverter.convert].
 *
 * @see LevelConverter
 */
public data class Level(
    val name: String,
    val value: Int
) {

    /**
     * Popular logging levels.
     *
     * Name properties use the words more popular among logging frameworks and implementations.
     * Level values repeat those from `java.util.logging.Level` for easier compatibility.
     */
    public companion object {

        @JvmField
        public val OFF: Level = Level("OFF", Int.MAX_VALUE)

        @JvmField
        public val FATAL: Level = Level("FATAL", 2000)

        @JvmField
        public val ERROR: Level = Level("ERROR", 1000)

        @JvmField
        public val SEVERE: Level = Level("SEVERE", ERROR.value)

        @JvmField
        public val WARNING: Level = Level("WARNING", 900)

        @JvmField
        public val INFO: Level = Level("INFO", 800)

        @JvmField
        public val CONFIG: Level = Level("CONFIG", 700)

        @JvmField
        public val DEBUG: Level = Level("DEBUG", 500)

        @JvmField
        public val FINE: Level = Level("FINE", DEBUG.value)

        @JvmField
        public val FINER: Level = Level("FINER", 400)

        @JvmField
        public val TRACE: Level = Level("TRACE", FINER.value)

        @JvmField
        public val FINEST: Level = Level("FINEST", 300)

        @JvmField
        public val ALL: Level = Level("ALL", Int.MIN_VALUE)
    }
}

/**
 * Compares the levels using their [values][Level.value].
 */
public operator fun Level.compareTo(other: Level): Int = value.compareTo(other.value)
