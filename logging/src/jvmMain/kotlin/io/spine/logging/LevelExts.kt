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

@file:JvmName("Levels")

package io.spine.logging

import java.util.logging.Level as JLevel

/**
 * Maps [Level] values to its Java logging counterparts.
 *
 * @see [JLevel.toLevel]
 */
public fun Level.toJavaLogging(): JLevel = when (this) {
    Level.DEBUG -> JLevel.FINE
    Level.INFO -> JLevel.INFO
    Level.WARNING -> JLevel.WARNING
    Level.ERROR -> JLevel.SEVERE
    Level.ALL -> JLevel.ALL
    else -> ConvertedLevel(this)
}

/**
 * Opens the constructor of [JLevel] for creating a converted instance.
 */
@Suppress("serial")
private class ConvertedLevel(level: Level) : JLevel(level.name, level.value)

/**
 * Converts a Java logging level to [Level].
 *
 * @see [Level.toJavaLogging]
 */
public fun JLevel.toLevel(): Level = when (this) {
    JLevel.FINE -> Level.DEBUG
    JLevel.INFO -> Level.INFO
    JLevel.WARNING -> Level.WARNING
    JLevel.SEVERE -> Level.ERROR
    else -> Level(name, intValue())
}

/**
 * Compares Java logging levels using their [values][JLevel.intValue].
 */
public operator fun JLevel.compareTo(other: JLevel): Int =
    intValue().compareTo(other.intValue())
