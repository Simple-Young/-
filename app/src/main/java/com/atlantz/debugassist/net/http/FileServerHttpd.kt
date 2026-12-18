package com.atlantz.debugassist.net.http

import fi.iki.elonen.NanoHTTPD
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File
import java.io.FileInputStream
import java.net.URLConnection
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Minimal read-only HTTP file server on NanoHTTPD.
 * GET / lists the root directory; any sub-path serves the file for download.
 * Path traversal outside the root is rejected.
 */
class FileServerHttpd(
    private val rootDir: File,
    port: Int,
) : NanoHTTPD("0.0.0.0", port) {

    private val _logs = MutableStateFlow<List<String>>(emptyList())
    val logs: StateFlow<List<String>> = _logs

    private val maxLogs = 500

    private fun log(msg: String) {
        val ts = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        val updated = _logs.value + "[$ts] $msg"
        _logs.value = if (updated.size > maxLogs) updated.takeLast(maxLogs) else updated
    }

    override fun serve(session: IHTTPSession): Response {
        val uri = session.uri ?: "/"
        log("${session.remoteIpAddress ?: "?"} GET $uri")
        val requested = resolveSafely(uri)
            ?: return newFixedLengthResponse(Response.Status.FORBIDDEN, MIME_PLAINTEXT, "Forbidden\n")

        if (requested.isDirectory) {
            return directoryListing(requested, uri)
        }
        if (!requested.isFile) {
            return newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "Not found\n")
        }
        return serveFile(requested)
    }

    /** Resolve uri within rootDir; null if it escapes the root. */
    private fun resolveSafely(uri: String): File? {
        val root = rootDir.canonicalFile
        val f = File(root, uri.removePrefix("/")).canonicalFile
        // 按路径段比较：只比较路径前缀字符串的话，同级目录（root 与 root2）会被当成根目录之内
        return if (f.path == root.path || f.path.startsWith(root.path + File.separator)) f else null
    }

    private fun directoryListing(dir: File, uri: String): Response {
        val base = if (uri.endsWith("/")) uri else "$uri/"
        val entries = dir.listFiles()?.sortedWith(
            compareByDescending<File> { it.isDirectory }.thenBy { it.name.lowercase(Locale.US) }
        ) ?: emptyList()

        val sb = StringBuilder()
        sb.append("<!DOCTYPE html><html><head><meta charset=\"utf-8\">")
        sb.append("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\">")
        sb.append("<title>Debug Assist Files</title></head><body>")
        sb.append("<h3>").append(escape(base)).append("</h3><hr><ul>")
        if (base != "/") {
            sb.append("<li><a href=\"../\">../</a></li>")
        }
        for (f in entries) {
            val name = f.name + if (f.isDirectory) "/" else ""
            val size = if (f.isFile) " (${formatSize(f.length())})" else ""
            sb.append("<li><a href=\"")
                .append(escape(base + f.name)).append("\">")
                .append(escape(name)).append("</a>").append(size).append("</li>")
        }
        sb.append("</ul><hr><p>Debug Assist HTTP server</p></body></html>")
        return newFixedLengthResponse(Response.Status.OK, "text/html", sb.toString())
    }

    private fun serveFile(f: File): Response {
        val mime = guessMime(f)
        return try {
            // 固定长度响应（带 Content-Length）：网关等嵌入式 curl 不支持 chunked 编码
            newFixedLengthResponse(Response.Status.OK, mime, FileInputStream(f), f.length())
        } catch (e: Exception) {
            newFixedLengthResponse(Response.Status.INTERNAL_ERROR, MIME_PLAINTEXT, "Read error\n")
        }
    }

    private fun guessMime(f: File): String {
        val byName = URLConnection.guessContentTypeFromName(f.name)
        return byName ?: "application/octet-stream"
    }

    private fun formatSize(n: Long): String = when {
        n < 1024 -> "$n B"
        n < 1024 * 1024 -> "%.1f KB".format(n / 1024.0)
        n < 1024L * 1024 * 1024 -> "%.1f MB".format(n / 1024.0 / 1024)
        else -> "%.1f GB".format(n / 1024.0 / 1024 / 1024)
    }

    private fun escape(s: String): String =
        s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
}
