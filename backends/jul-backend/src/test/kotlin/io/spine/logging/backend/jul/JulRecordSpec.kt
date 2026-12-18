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

package io.spine.logging.backend.jul

import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeSameInstanceAs
import io.spine.logging.KeyValueHandler
import io.spine.logging.LogContext.Key
import io.spine.logging.MetadataKey
import io.spine.logging.backend.Metadata
import io.spine.logging.backend.jul.given.StubLogData
import io.spine.logging.backend.jul.given.StubMetadata
import io.spine.logging.context.Tags
import java.time.Instant.ofEpochMilli
import java.util.concurrent.TimeUnit.NANOSECONDS
import java.util.logging.Level
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

/**
 * Tests [JulRecord].
 *
 * @see <a href="https://rb.gy/4cncp">Original Java code</a> for historical context.
 */
@DisplayName("`JulRecord` should")
internal class JulRecordSpec {

    companion object {
        private val INT_KEY = MetadataKey.single<Int>("int")
        private val STR_KEY = MetadataKey.single<String>("str")
        private val PATH_KEY =
            object : MetadataKey<String>("path", String::class, true) {
                override fun emitRepeated(values: Iterator<String>, kvh: KeyValueHandler) {
                    val joined = values.asSequence().joinToString("/")
                    kvh.handle(label, joined)
                }
            }
        private const val LITERAL = "literal message"
    }

    @Nested inner class
    `return the provided` {

        @Test
        fun `log level`() {
            val level = Level.FINER
            val data = StubLogData("").setLevel(level)
            val record = JulRecord.create(data, Metadata.empty())
            record.level shouldBe level
        }

        @Test
        fun `literal message`() {
            val data = StubLogData(LITERAL)
            val record = JulRecord.create(data, Metadata.empty())
            record.message shouldBe LITERAL
            record.parameters.shouldBeEmpty()
        }

        @Test
        fun `logger name and log site info`() {
            val data = StubLogData("")
            val record = JulRecord.create(data, Metadata.empty())
            record.loggerName shouldBe data.loggerName
            record.sourceClassName shouldBe data.logSite.className
            record.sourceMethodName shouldBe data.logSite.methodName
        }

        @Test
        fun `'Throwable' cause`() {
            val cause = Throwable("Goodbye World")
            val data = StubLogData("").addMetadata(Key.LOG_CAUSE, cause)
            val record = JulRecord.create(data, Metadata.empty())
            record.thrown shouldBeSameInstanceAs cause
        }
    }

    @Nested inner class
    `append to message` {

        @Test
        fun `log statement metadata`() {
            val timestampNanos = 123456789000L
            val intValue = 23
            val strValue = "test value"

            val data = StubLogData(LITERAL)
                .setTimestampNanos(timestampNanos)
                .addMetadata(INT_KEY, intValue)
                .addMetadata(STR_KEY, strValue)
            val record = JulRecord.create(data, Metadata.empty())

            val expectedMetadata = "int=$intValue str=\"$strValue\""
            record.message shouldBe "$LITERAL [CONTEXT $expectedMetadata ]"
            record.instant shouldBe ofEpochMilli(NANOSECONDS.toMillis(timestampNanos))
            record.parameters.shouldBeEmpty()
        }

        @Test
        fun `merged scope and log statement metadata`() {
            val intValue = 23
            val strValue = "test value"
            val pathTree = listOf("foo", "bar", "baz")

            val scope = StubMetadata()
                .add(PATH_KEY, pathTree[0])
                .add(INT_KEY, intValue)
                .add(PATH_KEY, pathTree[1])
            val data = StubLogData(LITERAL)
                .addMetadata(STR_KEY, strValue)
                .addMetadata(PATH_KEY, pathTree[2])
            val record = JulRecord.create(data, scope)

            val expectedPath = pathTree.joinToString("/")
            val expectedMetadata = "path=\"$expectedPath\" int=$intValue str=\"$strValue\""
            record.message shouldBe "$LITERAL [CONTEXT $expectedMetadata ]"
        }

        @Test
        fun `provided tags`() {
            val (foo, fooValue) = "foo" to "FOO"
            val (bar, barValue) = "bar" to "BAR"
            val baz = "baz"

            val tags = Tags.builder()
                .addTag(foo, fooValue)
                .addTag(bar, barValue)
                .addTag(baz)
                .build()
            val data = StubLogData(LITERAL).addMetadata(Key.TAGS, tags)
            val record = JulRecord.create(data, Metadata.empty())

            // Tags are returned in alphabetical order.
            val expectedTags = "$bar=\"$barValue\" $baz=true $foo=\"$fooValue\""
            record.message shouldBe "$LITERAL [CONTEXT $expectedTags ]"
        }
    }

    @Test
    fun `handle a nullable literal message`() {
        val data = StubLogData(null).setLevel(Level.WARNING)
        val record = JulRecord.create(data, Metadata.empty())
        record.message shouldBe "null"
        record.parameters.shouldBeEmpty()
    }

    @Test
    fun `handle runtime errors happening during the logging`() {
        val passedCause = Throwable("Original Cause")
        val data = StubLogData(LITERAL).addMetadata(Key.LOG_CAUSE, passedCause)
        val error = RuntimeException()
        val record = JulRecord.error(error, data, Metadata.empty())
        record.thrown shouldBe error
        record.message shouldNotBe LITERAL
        record.message shouldContain "message: $LITERAL"
        record.message shouldContain passedCause.message!!
    }

    @Test
    fun `handle nullable arguments`() {
        val data = StubLogData("value=null")
        val record = JulRecord.create(data, Metadata.empty())
        record.message shouldBe "value=null"
    }

    @Test
    fun `have string representation`() {
        // LogData may behave differently with and without arguments.
        var data = StubLogData("Answer=42")
        var record = JulRecord.create(data, Metadata.empty())
        var stringifiedRecord = record.toString()

        // From the `SimpleLogRecord`'s point of view,
        // we do not have arguments after formatting.
        stringifiedRecord shouldContain "  message: Answer=42"
        stringifiedRecord shouldContain "  arguments: []"
        stringifiedRecord shouldContain "  original message: Answer=42"

        data = StubLogData(LITERAL)
        record = JulRecord.create(data, Metadata.empty())
        stringifiedRecord = record.toString()

        stringifiedRecord shouldContain "  message: $LITERAL"
        stringifiedRecord shouldContain "  arguments: []"
        stringifiedRecord shouldContain "  original message: $LITERAL"
    }
}
