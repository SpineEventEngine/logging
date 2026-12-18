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

package io.spine.logging.backend.log4j2.given

import java.util.concurrent.atomic.AtomicInteger
import kotlin.reflect.KClass
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.core.Appender
import org.apache.logging.log4j.core.LogEvent
import org.apache.logging.log4j.core.Logger
import org.apache.logging.log4j.core.LoggerContext
import org.apache.logging.log4j.Level as Log4jLevel

private val serialNumbers = AtomicInteger()

/**
 * Creates a logger with a unique name and the given [appender]
 * in the default logger context.
 *
 * The name is composed of the simple name of the given [suite] class and
 * a serial number. A unique name produces a different logger for each test,
 * so that per-logger settings do not leak between tests.
 *
 * Any appenders configured previously, such as the default console
 * appender, are removed.
 */
internal fun createLogger(suite: KClass<*>, appender: Appender): Logger =
    (LogManager.getLogger(uniqueNameFor(suite)) as Logger).prepare(appender)

/**
 * Creates a logger with a unique name and the given [appender]
 * in this [LoggerContext].
 *
 * See [createLogger] for the naming scheme and the appender handling.
 */
internal fun LoggerContext.createLogger(suite: KClass<*>, appender: Appender): Logger =
    getLogger(uniqueNameFor(suite)).prepare(appender)

private fun uniqueNameFor(suite: KClass<*>): String {
    val testSerial = serialNumbers.incrementAndGet()
    return "%s_%02d".format(suite.java.simpleName, testSerial)
}

private fun Logger.prepare(appender: Appender): Logger = apply {
    level = Log4jLevel.TRACE
    appenders.forEach { removeAppender(it.value) }
    addAppender(appender)
}

/**
 * Returns a formatted message from this [LogEvent].
 */
internal val LogEvent.formatted
    get() = message.formattedMessage
