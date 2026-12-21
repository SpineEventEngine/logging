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

import io.spine.annotation.VisibleForTesting
import io.spine.logging.LoggingFactory.loggingDomainOf
import io.spine.logging.backend.LoggerBackend
import io.spine.logging.backend.Platform
import kotlin.reflect.KClass

/**
 * The default implementation of [AbstractLogger] which returns the basic [LoggingApi]
 * and uses the default parser and system configured backend.
 *
 * Note that when extending the logging API or specifying a new parser, you will need to create a
 * new logger class (rather than extending this one). Unlike the [LogContext] class,
 * which must be extended in order to modify the logging API, this class is not generified and thus
 * cannot be modified to produce a different logging API.
 *
 * The choice to prevent direct extension of loggers was made to ensure that users
 * of a specific logger implementation always get the same behavior.
 *
 * @property cls The class for which this logger works.
 *
 * @param backend The backend for this logger.
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/main/java/com/google/common/flogger/FluentLogger.java">
 *     Original Java code</a> for historical context.
 */
public class Logger(
    private val cls: KClass<*>,
    backend: LoggerBackend
) : AbstractLogger<Logger.Api>(backend) {

    /**
     * The non-wildcard, fully specified, logging API for this logger. Fluent logger implementations
     * should specify a non-wildcard API like this with which to generify the abstract logger.
     *
     * It is possible to add methods to this logger-specific API directly, but it is recommended that
     * a separate top-level API and LogContext is created, allowing it to be shared by other
     * implementations.
     */
    public interface Api : LoggingApi<Api>

    /**
     * The non-wildcard, fully specified, no-op API implementation. This is required to provide a
     * no-op implementation whose type is compatible with this logger's API.
     */
    internal class NoOp : LoggingApi.NoOp<Api>(), Api

    public companion object {

        /**
         * Singleton instance of the no-op API.
         *
         * This variable is purposefully declared as an instance of the [NoOp] type
         * instead of the [Api] type. This helps ProGuard optimization recognize the type of
         * this field easier. This allows ProGuard to strip away low-level logs in Android apps in
         * fewer optimization passes. Do not change this to 'Api', or any less specific type.
         */
        @VisibleForTesting
        @JvmField
        internal val NO_OP = NoOp()
    }

    override fun at(level: Level): Api {
        val loggerName = getName()
        val mappedLevel = Platform.getMappedLevel(loggerName)
        if (Level.OFF == mappedLevel) {
            return NO_OP
        }
        val isLoggable = isLoggable(level)
        val isForced = Platform.shouldForceLogging(loggerName, level, isLoggable)
        return if (isLoggable || isForced) {
            Context(level, isForced).also {
                val loggingDomain = loggingDomainOf(cls)
                if (loggingDomain.name.isNotEmpty()) {
                    it.withLoggingDomain(loggingDomain)
                }
            }
        } else {
            NO_OP
        }
    }

    /**
     * Logging context implementing the fully specified API for this logger.
     */
    @VisibleForTesting
    internal inner class Context(level: Level, isForced: Boolean) :
        LogContext<Logger, Api>(level, isForced), Api {

        override fun getLogger(): Logger = this@Logger

        override fun api(): Api = this

        override fun noOp(): Api = NO_OP
    }
}
