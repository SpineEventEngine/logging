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

plugins {
    `jvm-module`
}

dependencies {
    testImplementation(project(":logging"))
    testImplementation(project(":fixtures"))

    /**
     * Adds the default backend and context to the classpath.
     *
     * The logging `Platform` discovers backend and context implementations
     * automatically via Java's `ServiceLoader`. A user doesn't need to
     * interact with “hard” classes from these dependencies. So, they are
     * usually added to the [runtimeOnly] configuration.
     *
     * But for this test, it is important to make sure that the actually
     * discovered implementations match the test expectations. With a small
     * chance, but the `Platform` may surprisingly load another, unexpected
     * backend, and it will pass all tests.
     *
     * So, we use “hard” classes from these dependencies to assert that
     * the actually loaded backend and context match the test expectations.
     */
    testImplementation(project(":jul-backend"))
    testImplementation(project(":std-context"))
}
