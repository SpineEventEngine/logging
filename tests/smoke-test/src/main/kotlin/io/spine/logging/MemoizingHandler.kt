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

import java.io.ByteArrayOutputStream
import java.util.logging.SimpleFormatter
import java.util.logging.StreamHandler
import kotlin.text.Charsets.UTF_8

/**
 * A Java Logging handler that remembers the logged messages.
 *
 * When installed, this handler remembers the stream of logged messages
 * as a whole, not distinguishing particular statements from each other.
 */
internal class MemoizingHandler(
    private val out: ByteArrayOutputStream = ByteArrayOutputStream()
) : StreamHandler(out, SimpleFormatter()) {

    /**
     * Returns the remembered messages concatenated to a single string.
     */
    fun result(): String {
        flush()
        return out.toString(UTF_8)
    }
}
