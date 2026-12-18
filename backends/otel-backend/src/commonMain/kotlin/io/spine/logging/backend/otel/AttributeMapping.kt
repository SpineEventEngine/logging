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

@file:OptIn(ExperimentalApi::class)

package io.spine.logging.backend.otel

import io.opentelemetry.kotlin.ExperimentalApi
import io.opentelemetry.kotlin.attributes.AttributesMutator
import io.spine.logging.LogContext
import io.spine.logging.backend.LogData
import io.spine.logging.backend.MetadataHandler
import io.spine.logging.backend.MetadataProcessor
import io.spine.logging.context.Tags

/**
 * The prefix applied to individual [Tags] entries.
 *
 * Tag names and metadata-key labels share the same identifier namespace — both are
 * validated by `checkMetadataIdentifier` — so a tag and a metadata key with the same
 * name would otherwise map to the same attribute and overwrite each other. The `tag.`
 * prefix keeps tags in their own namespace.
 */
private const val TAG_PREFIX = "tag."

/**
 * Records the log site of the given [data] as OpenTelemetry `code.*`
 * semantic-convention attributes.
 */
internal fun AttributesMutator.putLogSite(data: LogData) {
    val site = data.logSite
    setStringAttribute("code.namespace", site.className)
    setStringAttribute("code.function", site.methodName)
    site.fileName?.let { setStringAttribute("code.filepath", it) }
    if (site.lineNumber > 0) {
        setLongAttribute("code.lineno", site.lineNumber.toLong())
    }
}

/**
 * Records the scope and log-site [metadata] as attributes.
 *
 * Each key becomes an attribute named after its label. The throwable carried under
 * [LogContext.Key.LOG_CAUSE] is ignored here, as it is emitted as the log record's
 * exception; [Tags] are expanded into individual `tag.<name>` attributes.
 */
internal fun AttributesMutator.putMetadata(metadata: MetadataProcessor) {
    metadata.process(attributeHandler, this)
}

private val attributeHandler: MetadataHandler<AttributesMutator> =
    MetadataHandler.builder<AttributesMutator> { key, value, mutator ->
        mutator.putValue(key.label, value)
    }.setDefaultRepeatedHandler { key, values, mutator ->
        mutator.putValues(key.label, values)
    }.addHandler(LogContext.Key.TAGS) { _, tags, mutator ->
        mutator.putTags(tags)
    }.ignoring(
        // The cause is emitted as the record's exception, not as an attribute.
        LogContext.Key.LOG_CAUSE,
        // The event name is emitted via `Logger.emit(eventName = …)`, not as an attribute.
        EVENT_NAME
    ).build()

// OpenTelemetry attributes have only `Long` and `Double` numeric types, so `Int`/`Short`/
// `Byte` widen to `Long` and `Float` widens to `Double` — the original Kotlin type is not
// preserved on the wire.
private fun AttributesMutator.putValue(name: String, value: Any) {
    when (value) {
        is Boolean -> setBooleanAttribute(name, value)
        is Byte, is Short, is Int, is Long -> setLongAttribute(name, (value as Number).toLong())
        is Float, is Double -> setDoubleAttribute(name, (value as Number).toDouble())
        is String -> setStringAttribute(name, value)
        else -> setStringAttribute(name, value.toString())
    }
}

private fun AttributesMutator.putValues(name: String, values: Iterator<Any>) {
    val list = values.asSequence().toList()
    if (list.isEmpty()) {
        return
    }
    // Dispatch on the whole list, not just its first element: a `repeated<Any>` key may
    // hold mixed types, so fall back to a string list rather than risk a `ClassCastException`.
    when {
        list.all { it is Boolean } -> setBooleanListAttribute(name, list.map { it as Boolean })
        list.all { it is Byte || it is Short || it is Int || it is Long } ->
            setLongListAttribute(name, list.map { (it as Number).toLong() })
        list.all { it is Float || it is Double } ->
            setDoubleListAttribute(name, list.map { (it as Number).toDouble() })
        list.all { it is String } -> setStringListAttribute(name, list.map { it as String })
        else -> setStringListAttribute(name, list.map { it.toString() })
    }
}

private fun AttributesMutator.putTags(tags: Tags) {
    for ((name, values) in tags.asMap()) {
        val attributeKey = TAG_PREFIX + name
        val present = values.filterNotNull()
        when {
            // A label-only tag carries no value; record its presence.
            present.isEmpty() -> setBooleanAttribute(attributeKey, true)
            present.size == 1 -> putValue(attributeKey, present.first())
            // A tag may hold values of mixed types; render them as strings.
            else -> setStringListAttribute(attributeKey, present.map { it.toString() })
        }
    }
}
