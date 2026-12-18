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

import kotlin.annotation.AnnotationTarget.CLASS

/**
 * An annotation for classes that define a logging domain for loggers
 * created for the class.
 *
 * Logging statements for classes with the same logging domain are
 * [prefixed][LoggingDomain.messagePrefix] with the name of the logging
 * domain in square brackets.
 */
@Target(CLASS)
@Retention
public annotation class LoggingDomain(public val name: String) {

    public companion object {

        /**
         * A no-op instance of `LoggingDomain` returned for classes
         * without an associated logging domain.
         */
        public val noOp: LoggingDomain = LoggingDomain("")
    }
}

/**
 * Obtains the string to be prepended before logging statements for the classes
 * [belonging][LoggingFactory.loggingDomainOf] to this `LoggingDomain`.
 *
 * If the logging domain is not defined for a class, logging statements for it
 * will not be prefixed. Otherwise, the prefix would be the name of the logging domain
 * in square brackets followed by a space.
 *
 * If the receiver is `null`, the prefix is empty.
 */
public val LoggingDomain?.messagePrefix: String
    get() = if (this?.name?.isEmpty() != false) "" else "[$name] "
