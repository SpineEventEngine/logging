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

package io.spine.logging.backend

import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.spine.logging.LogContext.Key
import io.spine.logging.MetadataKey
import io.spine.logging.backend.given.FakeLogData
import io.spine.logging.backend.given.FakeMetadata
import io.spine.logging.context.Tags
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

/**
 * Tests for [SimpleMessageFormatter].
 *
 * @see <a href="https://github.com/google/flogger/blob/cb9e836a897d36a78309ee8badf5cad4e6a2d3d8/api/src/test/java/com/google/common/flogger/backend/SimpleMessageFormatterTest.java">
 *     Original Java code</a> for historical context.
 */
@DisplayName("`SimpleMessageFormatter` should")
internal class SimpleMessageFormatterSpec {

    companion object {
        private val INT_KEY = MetadataKey.repeated<Int>("int")
        private val BOOL_KEY = MetadataKey.single<Boolean>("bool")
        private val STRING_KEY = MetadataKey.single<String>("string")
        private val EMPTY_SCOPE = Metadata.empty()
        private const val LITERAL = "Hello World"
    }

    @Nested
    inner class
    `format a literal` {

        @Test
        fun `without metadata`() {
            val logged = FakeLogData(LITERAL)
            format(logged, EMPTY_SCOPE) shouldBeSameInstanceAs LITERAL
        }

        @Test
        fun `with metadata`() {
            val logged = FakeLogData(LITERAL).addMetadata(BOOL_KEY, true)
            format(logged, EMPTY_SCOPE) shouldBe "$LITERAL [CONTEXT bool=true ]"
        }

        @Test
        fun `with a cause`() {
            // Having a cause is a special case and never formatted.
            val cause: Throwable = IllegalArgumentException("Badness")
            val logged = FakeLogData(LITERAL).addMetadata(Key.LOG_CAUSE, cause)
            format(logged, EMPTY_SCOPE) shouldBeSameInstanceAs LITERAL
        }

        @Test
        fun `with scope metadata`() {
            val logged = FakeLogData(LITERAL)
            val scopeData = FakeMetadata().add(INT_KEY, 42)
            format(logged, scopeData) shouldBe "$LITERAL [CONTEXT int=42 ]"
        }
    }

    @Nested
    inner class
    `append formatted log message and metadata` {

        /**
         * Parsing and basic formatting are well tested in [BaseMessageFormatterSpec].
         */
        @Test
        fun `to an empty buffer`() {
            val logged = FakeLogData("answer=42")
            appendFormatted(logged, EMPTY_SCOPE) shouldBe "answer=42"

            val scope = FakeMetadata().add(INT_KEY, 1)
            appendFormatted(logged, scope) shouldBe "answer=42 [CONTEXT int=1 ]"

            val cause: Throwable = IllegalArgumentException("Badness")
            logged.addMetadata(Key.LOG_CAUSE, cause)
            appendFormatted(logged, scope) shouldBe "answer=42 [CONTEXT int=1 ]"

            logged.addMetadata(INT_KEY, 2)
            appendFormatted(logged, scope) shouldBe "answer=42 [CONTEXT int=1 int=2 ]"

            // Note that values are grouped by a key, and keys are emitted
            // in “encounter order” (scope first).
            scope.add(STRING_KEY, "Hi")
            appendFormatted(logged, scope) shouldBe "answer=42 [CONTEXT int=1 int=2 string=\"Hi\" ]"

            // Tags get embedded as metadata, and format in metadata order.
            // So while tag keys are ordered locally, mixing tags and metadata
            // does not result in a global ordering of context keys.
            val tags = Tags.builder()
                .addTag("two", "bar")
                .addTag("one", "foo")
                .build()
            logged.addMetadata(Key.TAGS, tags)
            val withTags = "answer=42 [CONTEXT int=1 int=2 string=\"Hi\" one=\"foo\" two=\"bar\" ]"
            appendFormatted(logged, scope) shouldBe withTags
        }

        @Test
        fun `to a non-empty buffer`() {
            val tags = Tags.builder()
                .addTag("two", "bar")
                .addTag("one", "foo")
                .build()
            val logged = FakeLogData("message").addMetadata(Key.TAGS, tags)
            val scope = FakeMetadata().add(STRING_KEY, "Hi")

            val formatter = SimpleMessageFormatter.getDefaultFormatter()
            val metadata = MetadataProcessor.forScopeAndLogSite(scope, logged.metadata)

            val formatted = formatter.format(logged, metadata)
            formatted shouldBe "message [CONTEXT string=\"Hi\" one=\"foo\" two=\"bar\" ]"

            val buffer = StringBuilder("PREFIX: ")
            val appended = formatter.append(logged, metadata, buffer)
            "$appended" shouldBe "PREFIX: message [CONTEXT string=\"Hi\" one=\"foo\" two=\"bar\" ]"
        }

        @Test
        fun `ignoring the given key`() {
            val tags = Tags.builder()
                .addTag("two", "bar")
                .addTag("one", "foo")
                .build()
            val logged = FakeLogData("msg").addMetadata(Key.TAGS, tags)
            val scope = FakeMetadata().add(STRING_KEY, "Hi")
            val formatter = SimpleMessageFormatter.getSimpleFormatterIgnoring(STRING_KEY)

            // Cause is ignored in “simple” message formatting, and should not appear
            // in the output even though it is not explicitly ignored above.
            val cause: Throwable = IllegalArgumentException("Badness")
            logged.addMetadata(Key.LOG_CAUSE, cause)
            val metadata = MetadataProcessor.forScopeAndLogSite(scope, logged.metadata)
            formatter.format(logged, metadata) shouldBe "msg [CONTEXT one=\"foo\" two=\"bar\" ]"

            val buffer = StringBuilder("PREFIX: ")
            val appended = formatter.append(logged, metadata, buffer)
            "$appended" shouldBe "PREFIX: msg [CONTEXT one=\"foo\" two=\"bar\" ]"
        }
    }
}

private fun format(logData: LogData, scope: Metadata): String {
    val metadata = MetadataProcessor.forScopeAndLogSite(scope, logData.metadata)
    return SimpleMessageFormatter.getDefaultFormatter().format(logData, metadata)
}

private fun appendFormatted(logData: LogData, scope: Metadata): String {
    val metadata = MetadataProcessor.forScopeAndLogSite(scope, logData.metadata)
    return SimpleMessageFormatter.getDefaultFormatter()
        .append(logData, metadata, StringBuilder())
        .toString()
}
