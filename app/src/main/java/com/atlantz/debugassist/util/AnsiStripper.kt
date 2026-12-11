package com.atlantz.debugassist.util

/**
 * Strips ANSI escape sequences (CSI / OSC) from terminal output.
 * Debug tool scope: display plain text only, no VT100 emulation.
 */
object AnsiStripper {

    // CSI: ESC [ ... final byte; OSC: ESC ] ... BEL or ESC \
    private val CSI = Regex("\u001B\\[[0-9;?]*[a-zA-Z]")
    private val OSC = Regex("\u001B\\][^\u0007\u001B]*(\u0007|\u001B\\\\)")
    private val MISC = Regex("\u001B[()][0-9A-B]") // charset selection
    private val LONE_ESC = Regex("\u001B")

    fun strip(text: String): String =
        text
            .replace(OSC, "")
            .replace(CSI, "")
            .replace(MISC, "")
            .replace(LONE_ESC, "")

    /** Normalize \r\n and lone \r into a single canonical newline. */
    fun normalizeNewlines(text: String): String =
        text.replace("\r\n", "\n").replace('\r', '\n')
}
