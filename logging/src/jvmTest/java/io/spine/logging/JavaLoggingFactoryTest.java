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

package io.spine.logging;

import io.spine.logging.given.LoggingEnum;
import io.spine.logging.given.LoggingUtility;
import io.spine.logging.given.LoggingUtilityA;
import io.spine.logging.given.LoggingUtilityB;
import kotlin.Unit;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.function.Supplier;

import static com.google.common.truth.Truth.assertThat;
import static io.spine.logging.backend.probe.CaptureLogDataKt.captureLogData;

@DisplayName("In Java, `LoggingFactory` should")
class JavaLoggingFactoryTest {

    @Nested
    @DisplayName("create a logger for the enclosing")
    class CreateLoggerForEnclosing {

        @Test
        @DisplayName("class")
        void clazz() {
            var logged = captureLogData(() -> {
                var logger = LoggingUtility.usedLogger();
                logger.atInfo().log();
                return Unit.INSTANCE;
            });
            var expectedLogger = LoggingUtility.class.getName();
            assertThat(logged.size()).isEqualTo(1);
            assertThat(logged.get(0).getLoggerName()).isEqualTo(expectedLogger);
        }

        @Test
        @DisplayName("nested class")
        void nestedClass() {
            var logged = captureLogData(() -> {
                var logger = LoggingUtility.NestedUtility.usedLogger();
                logger.atInfo().log();
                return Unit.INSTANCE;
            });
            var expectedLogger = LoggingUtility.NestedUtility.class.getName();
            assertThat(logged.size()).isEqualTo(1);
            assertThat(logged.get(0).getLoggerName()).isEqualTo(expectedLogger);
        }

        @Test
        @DisplayName("enum class")
        void enumClass() {
            var logged = captureLogData(() -> {
                var logger = LoggingEnum.usedLogger();
                logger.atInfo().log();
                return Unit.INSTANCE;
            });
            var expectedLogger = LoggingEnum.class.getName();
            assertThat(logged.size()).isEqualTo(1);
            assertThat(logged.get(0).getLoggerName()).isEqualTo(expectedLogger);
        }

        @Test
        @DisplayName("anonymous class")
        @SuppressWarnings("TypeMayBeWeakened") // Avoids explicit type declaration.
        void anonymousClass() {
            var anonymous =  new Supplier<>() {
                @Override
                public Logger get() {
                    return LoggingFactory.forEnclosingClass();
                }
            };
            var logged = captureLogData(() -> {
                var logger = anonymous.get();
                logger.atInfo().log();
                return Unit.INSTANCE;
            });
            var expectedLogger = anonymous.getClass().getName();
            assertThat(logged.size()).isEqualTo(1);
            assertThat(logged.get(0).getLoggerName()).isEqualTo(expectedLogger);
        }
    }

    @Test
    @DisplayName("provide the same logger for the same enclosing class")
    void provideSameLoggerForSameEnclosingClasses() {
        var logger1 = LoggingFactory.forEnclosingClass();
        var logger2 = LoggingFactory.forEnclosingClass();
        assertThat(logger1).isSameInstanceAs(logger2);
        assertThat(logger1).isEqualTo(logger2);
    }

    @Test
    @DisplayName("provide different loggers for different enclosing classes")
    void provideDifferentLoggerForDifferentEnclosingClasses() {
        var loggerA = LoggingUtilityA.usedLogger();
        var loggerB = LoggingUtilityB.usedLogger();
        assertThat(loggerA).isNotSameInstanceAs(loggerB);
        assertThat(loggerA).isNotEqualTo(loggerB);
    }
}
