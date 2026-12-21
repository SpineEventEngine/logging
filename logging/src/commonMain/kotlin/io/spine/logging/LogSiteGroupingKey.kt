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

/**
 * The key associated with a sequence of log site "grouping keys".
 *
 * These serve to specialize the log site key to group the behaviour of stateful
 * operations like rate limiting.
 *
 * This is used by the `per()` methods and is only public so backends can
 * reference the key to control formatting.
 */
public open class LogSiteGroupingKey : MetadataKey<Any>("group_by", Any::class, true) {

    override fun emitRepeated(values: Iterator<Any>, kvh: KeyValueHandler) {
        if (values.hasNext()) {
            val first = values.next()
            if (!values.hasNext()) {
                kvh.handle(label, first)
            } else {
                // In the very unlikely case there is more than one aggregation key, emit a list.
                val value = buildString {
                    append('[')
                    append(first)
                    do {
                        append(',')
                        append(values.next())
                    } while (values.hasNext())
                    append(']')
                }
                kvh.handle(label, value)
            }
        }
    }
}
