package com.examsov.ultimate

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipInputStream

data class ReadResult(val kind: String, val text: String, val note: String)

/** On-device readers. All source content is treated as untrusted data: only text is extracted. */
object DocReader {
    private const val MAX_URL_BYTES = 8 * 1024 * 1024

    fun displayName(ctx: Context, uri: Uri): String {
        ctx.contentResolver.query(uri, null, null, null, null)?.use { c ->
            val i = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (i >= 0 && c.moveToFirst()) return c.getString(i)
        }
        return uri.lastPathSegment ?: "document"
    }

    fun read(ctx: Context, uri: Uri, name: String): ReadResult {
        val mime = ctx.contentResolver.getType(uri) ?: ""
        val ext = name.substringAfterLast('.', "").lowercase()
        val stream = ctx.contentResolver.openInputStream(uri) ?: error("Cannot open file")
        stream.use { s ->
            return when {
                ext == "pdf" || mime == "application/pdf" -> pdf(s)
                ext == "docx" -> ReadResult("DOCX", docx(s), "")
                ext == "pptx" -> ReadResult("PPTX", pptx(s), "")
                ext == "html" || ext == "htm" || mime == "text/html" -> ReadResult("HTML", htmlToText(s.readBytes().decodeToString()), "")
                ext == "csv" || ext == "txt" || ext == "md" || mime.startsWith("text/") ->
                    ReadResult(if (ext == "csv") "CSV" else "TXT", s.readBytes().decodeToString(), "")
                else -> error("Unsupported file type (.$ext). Supported: PDF, TXT, DOCX, PPTX, HTML, CSV. Images/OCR are not available in this build.")
            }
        }
    }

    /** Page-by-page PDF text extraction. Pages are separated by form-feed. Failed/empty pages are reported. */
    fun pdf(s: InputStream): ReadResult {
        val doc = PDDocument.load(s)
        doc.use { d ->
            val n = d.numberOfPages
            val stripper = PDFTextStripper()
            val sb = StringBuilder()
            val failed = mutableListOf<Int>()
            val empty = mutableListOf<Int>()
            for (p in 1..n) {
                try {
                    stripper.startPage = p
                    stripper.endPage = p
                    val t = stripper.getText(d)
                    if (t.isBlank()) empty.add(p)
                    sb.append(t)
                } catch (e: Throwable) {
                    failed.add(p)
                }
                if (p < n) sb.append('\u000c')
            }
            val note = buildString {
                append("$n pages processed.")
                if (empty.isNotEmpty()) append(" No extractable text on pages ${compact(empty)} (likely scanned images; OCR is not available in this build).")
                if (failed.isNotEmpty()) append(" Extraction failed on pages ${compact(failed)}.")
            }
            return ReadResult("PDF", sb.toString(), note)
        }
    }

    private fun compact(l: List<Int>) = if (l.size > 30) l.take(30).joinToString(", ") + ", ... (${l.size} total)" else l.joinToString(", ")

    fun docx(s: InputStream): String {
        ZipInputStream(s).use { z ->
            while (true) {
                val e = z.nextEntry ?: break
                if (e.name == "word/document.xml") {
                    val xml = z.readBytes().decodeToString()
                    return xmlRuns(xml.replace("</w:p>", "\n").replace("<w:tab/>", "\t").replace("<w:br/>", "\n"))
                }
            }
        }
        error("word/document.xml not found; not a valid DOCX")
    }

    fun pptx(s: InputStream): String {
        val slides = sortedMapOf<Int, String>()
        ZipInputStream(s).use { z ->
            while (true) {
                val e = z.nextEntry ?: break
                val m = Regex("""ppt/slides/slide(\d+)\.xml""").matchEntire(e.name) ?: continue
                val xml = z.readBytes().decodeToString()
                slides[m.groupValues[1].toInt()] = xmlRuns(xml.replace("</a:p>", "\n"))
            }
        }
        if (slides.isEmpty()) error("No slides found; not a valid PPTX")
        return slides.values.joinToString("\u000c")
    }

    private fun xmlRuns(xml: String): String = unescape(xml.replace(Regex("<[^>]+>"), "")).lines().joinToString("\n") { it.trim() }

    private fun unescape(s: String) = s.replace("&lt;", "<").replace("&gt;", ">").replace("&quot;", "\"")
        .replace("&apos;", "'").replace("&nbsp;", " ").replace("&amp;", "&")

    fun htmlToText(html: String): String {
        var h = html.replace(Regex("(?is)<(script|style|noscript)[^>]*>.*?</\\1>"), " ")
        h = h.replace(Regex("(?i)<br\\s*/?>|</p>|</div>|</li>|</h\\d>|</tr>"), "\n")
        h = h.replace(Regex("<[^>]+>"), " ")
        return unescape(h).lines().joinToString("\n") { it.trim().replace(Regex("\\s+"), " ") }.replace(Regex("\n{3,}"), "\n\n").trim()
    }

    /** Fetch a public http(s) URL. No authentication or paywall bypass. */
    fun fetchUrl(url: String): ReadResult {
        val u = URL(url)
        require(u.protocol == "http" || u.protocol == "https") { "Only http/https URLs are supported" }
        val c = u.openConnection() as HttpURLConnection
        c.connectTimeout = 15000
        c.readTimeout = 30000
        c.instanceFollowRedirects = true
        c.setRequestProperty("User-Agent", "ExamSovereignAI/0.1 (study app)")
        val code = c.responseCode
        if (code !in 200..299) error("HTTP $code")
        val ctype = (c.contentType ?: "").lowercase()
        val bytes = c.inputStream.use { it.readNBytesCompat(MAX_URL_BYTES) }
        return if (ctype.contains("pdf") || url.lowercase().substringBefore('?').endsWith(".pdf"))
            pdf(ByteArrayInputStream(bytes)).let { it.copy(kind = "URL (PDF)") }
        else ReadResult("URL", htmlToText(bytes.decodeToString()), if (bytes.size >= MAX_URL_BYTES) "Truncated at 8 MB" else "")
    }

    private fun InputStream.readNBytesCompat(max: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buf = ByteArray(16 * 1024)
        while (out.size() < max) {
            val r = read(buf, 0, minOf(buf.size, max - out.size()))
            if (r < 0) break
            out.write(buf, 0, r)
        }
        return out.toByteArray()
    }
}
