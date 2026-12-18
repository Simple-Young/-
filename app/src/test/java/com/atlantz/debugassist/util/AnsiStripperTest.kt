package com.atlantz.debugassist.util

import org.junit.Assert.assertEquals
import org.junit.Test

class AnsiStripperTest {

    @Test
    fun `strips csi color and cursor sequences`() {
        val input = "\u001B[31mred\u001B[0m plain \u001B[2Jclear \u001B[?25l"
        assertEquals("red plain clear ", AnsiStripper.strip(input))
    }

    @Test
    fun `strips osc terminated by bel and by escape backslash`() {
        assertEquals("x", AnsiStripper.strip("\u001B]0;window title\u0007x"))
        assertEquals("x", AnsiStripper.strip("\u001B]8;;http://a/b\u001B\\x"))
    }

    @Test
    fun `strips charset selection and a lone escape`() {
        assertEquals("ab", AnsiStripper.strip("\u001B(Ba\u001B(0b"))
        assertEquals("ab", AnsiStripper.strip("a\u001Bb"))
    }

    @Test
    fun `keeps ordinary brackets and text untouched`() {
        assertEquals("[OK] a[b]c {d} e\\f", AnsiStripper.strip("[OK] a[b]c {d} e\\f"))
    }

    @Test
    fun `normalizes crlf and lone cr`() {
        assertEquals("a\nb\nc\nd", AnsiStripper.normalizeNewlines("a\r\nb\rc\nd"))
    }

    @Test
    fun `handles a realistic device prompt`() {
        val raw = "login:\r\n\u001B[1;32mroot@gw\u001B[0m:~# \u001B]0;gw\u0007"
        assertEquals("login:\nroot@gw:~# ", AnsiStripper.normalizeNewlines(AnsiStripper.strip(raw)))
    }
}
