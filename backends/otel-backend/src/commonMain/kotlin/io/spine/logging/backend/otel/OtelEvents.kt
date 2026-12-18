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

package io.spine.logging.backend.otel

import io.spine.logging.Level
import io.spine.logging.MetadataKey
import io.spine.logging.WithLogging

/**
 * The metadata key recognized by [OtelLoggerBackend] as the OpenTelemetry event name.
 *
 * When a log statement carries this key, the backend emits the record as a
 * log-based *event* — `Logger.emit(eventName = …)` — rather than a plain log
 * record, and the key itself is not duplicated as an attribute.
 *
 * This plays the role of the `otel.event.name` key recognized by the OpenTelemetry
 * Logback and Log4j appenders. The Spine metadata label must be a plain identifier
 * (letters, digits, underscore), so `otelEventName` is used; the value still becomes
 * the OpenTelemetry event name. With non-OpenTelemetry backends the key is treated
 * as ordinary metadata.
 */
public val EVENT_NAME: MetadataKey<String> = MetadataKey.single<String>("otelEventName")

/**
 * Emits a log-based OpenTelemetry event with the given [name].
 *
 * An event is an ordinary log statement that carries the [EVENT_NAME] metadata;
 * the OpenTelemetry backend maps it to `Logger.emit(eventName = name)`. Guarded by
 * the level, so a disabled event costs nothing — [message] is evaluated only when
 * the event is actually emitted.
 *
 * The [name] should be low-cardinality (for example, `acme.orders.OrderPlaced`),
 * per the OpenTelemetry event semantic conventions — dynamic values belong in
 * attributes added via [with][io.spine.logging.LoggingApi.with], not in the name.
 *
 * @param name The event name.
 * @param level The severity of the event. Defaults to [Level.INFO].
 * @param message Supplies the record body, evaluated lazily only when the event is
 *   enabled. Defaults to the [name].
 */
public fun WithLogging.logEvent(
    name: String,
    level: Level = Level.INFO,
    message: () -> String = { name },
) {
    logger.at(level)
        .with(EVENT_NAME, name)
        .log(message)
}
