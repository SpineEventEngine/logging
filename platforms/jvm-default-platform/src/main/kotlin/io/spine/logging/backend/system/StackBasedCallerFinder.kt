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

package io.spine.logging.backend.system

import com.google.errorprone.annotations.Immutable
import com.google.errorprone.annotations.ThreadSafe
import io.spine.logging.AbstractLogger
import io.spine.logging.LogSite
import io.spine.logging.backend.LogCallerFinder
import io.spine.logging.injectedLogSite
import io.spine.reflect.CallerFinder
import kotlin.reflect.KClass

/**
 * The default caller finder implementation for Java 9+.
 *
 * See class documentation in [LogCallerFinder] for important implementation restrictions.
 */
@Immutable
@ThreadSafe
public class StackBasedCallerFinder private constructor() : LogCallerFinder() {

    public override fun findLoggingClass(loggerClass: KClass<out AbstractLogger<*>>): String {
        val javaClass = loggerClass.java
        // We can skip at most only 1 method from the analysis, the inferLoggingClass() method itself.
        val caller = CallerFinder.findCallerOf(javaClass, 1)
        if (caller != null) {
            return caller.className
        }
        error("No caller found on the stack for: ${javaClass.name}")
    }

    public override fun findLogSite(loggerApi: KClass<*>, stackFramesToSkip: Int): LogSite {
        val javaClass = loggerApi.java
        // Skip an additional frame due to Throwable instantiation in this method.
        val caller = CallerFinder.findCallerOf(javaClass, stackFramesToSkip + 1)
        return if (caller == null) {
            LogSite.Invalid
        } else {
            injectedLogSite(
                caller.className.replace('.', '/'),
                caller.methodName,
                caller.lineNumber,
                caller.fileName
            )
        }
    }

    override fun toString(): String = "Default stack-based caller finder"

    public companion object {
        private val INSTANCE: LogCallerFinder = StackBasedCallerFinder()
        /** Called during logging platform initialization; MUST NOT call any code that might log. */
        @JvmStatic
        public fun getInstance(): LogCallerFinder = INSTANCE
    }
}
