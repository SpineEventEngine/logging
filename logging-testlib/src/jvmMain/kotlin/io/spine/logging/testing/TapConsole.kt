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

package io.spine.logging.testing

import java.io.ByteArrayOutputStream
import java.io.PrintStream

/**
 * Executes the given [action] and returns the text printed to the console.
 *
 * If your console output involves Java logging (directly or indirectly), please make sure
 * to call [ConsoleTap.install] before all your tests.
 *
 * @see ConsoleTap.install
 */
public fun tapConsole(action: () -> Unit): String {
    synchronized(ConsoleTap) {
        val tap = StringOutputStream()
        ConsoleTap.executeWithStream(tap, action)
        return tap.output()
    }
}

/**
 * This test fixture is designed to intercept and control output sent
 * to [System.out] and [System.err] during the execution of a given code block
 * when [tapConsole] function is called.
 *
 * ## Implementation note
 *
 * The primary purpose of this test fixture is to address a limitation of the Java Logging
 * framework, where the [ConsoleHandler][java.util.logging.ConsoleHandler] is initialized
 * with the stream tied to [System.err] during the parameterless constructor call.
 * This makes it impossible to replace [System.err] with a custom stream after
 * the logging framework is initialized, as `ConsoleHandler` continues using
 * the original [System.err] value.
 *
 * This fixture is deliberately constructed as an `object` that does not restore
 * the original streams after they are replaced. This approach provides a reliable solution
 * for the Java Logging framework's static binding to [System.err].
 *
 * Not restoring the streams does not affect our current testing requirements.
 * However, for more extensive testing scenarios that also involve console output
 * interception and complex interactions with the Java Logging framework's quirks,
 * this could potentially create issues.
 */
public object ConsoleTap {

    private val out = RedirectingPrintStream(System.out)
    private val err = RedirectingPrintStream(System.err)

    init {
        install()
    }

    /**
     * Ensures that stream redirections associated with [tapConsole] function are installed before
     * the function is called.
     *
     * Invoke this function in test suites before all the tests that call [tapConsole] to
     * ensure redirection of [System.out] and [System.err] streams.
     *
     * ## Capturing logging output
     * If your tests verify logging output, please take into account that instances of loggers
     * that you use may be already created with references to [System.out] and [System.err] streams
     * existing before this function is called. In such a case, [tapConsole] will not be able to
     * capture the logging output of these loggers. Calling this function before creation of
     * the loggers would solve the issue.
     */
    public fun install() {
        System.setOut(out)
        System.setErr(err)
    }

    internal fun executeWithStream(stream: PrintStream, action: () -> Unit) {
        out.redirect(stream)
        err.redirect(stream)
        try {
            action()
        } finally {
            out.restore()
            err.restore()
        }
    }
}

/**
 * Redirects the output to the given [PrintStream] and restores the original
 * stream when instructed.
 */
private class RedirectingPrintStream(initial: PrintStream): PrintStream(initial) {

    private var prevStream: PrintStream = initial

    fun redirect(newStream: PrintStream) {
        prevStream = out as PrintStream
        out = newStream
    }

    fun restore() {
        out = prevStream
    }
}

/**
 * A [PrintStream] that stores the output in a byte array and allows retrieving it.
 *
 * @param size The initial size of the underlying byte array, which grows as needed.
 */
private class StringOutputStream(size: Int = 4096): PrintStream(ByteArrayOutputStream(size), true) {

    /**
     * Flushes the underlying stream and returns the text written to it.
     */
    fun output(): String {
        out.flush()
        return out.toString()
    }
}
