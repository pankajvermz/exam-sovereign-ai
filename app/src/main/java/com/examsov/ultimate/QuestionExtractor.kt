package com.examsov.ultimate

data class ParsedQuestion(
    val number: String,
    val text: String,
    val options: List<String>,
    val answer: String?,
    val answerSource: String,
    val explanation: String?,
    val page: Int
)

/**
 * Deterministic (no LLM) question extractor. It preserves the original wording of the stem and
 * options, the original question number and the page (pages are separated by form-feed; page 0
 * means the source has no page information). It never invents answers: an answer is only set when
 * the source itself contains it (inline "Answer: B" or a unique answer-key entry).
 */
object QuestionExtractor {
    private val qStart = Regex("""^\s*(?:Q(?:uestion)?\s*\.?\s*)?(\d{1,3})\s*[.):\-]\s*(\S.*)$""", RegexOption.IGNORE_CASE)
    private val opt = Regex("""^\s*\(?([A-Da-d])[.)]\s*(\S.*)$""")
    private val ans = Regex("""^\s*(?:ans(?:wer)?|correct\s+(?:answer|option))\s*[:\-.)]?\s*\(?([A-Da-d])\)?(?:\W.*)?$""", RegexOption.IGNORE_CASE)
    private val expl = Regex("""^\s*(?:explanation|solution|reason)\s*[:\-]\s*(.*)$""", RegexOption.IGNORE_CASE)
    private val keyWhole = Regex("""^(?:\s*\d{1,3}\s*[-.):]?\s*\(?[A-Da-d]\)?\s*[,;]?)+\s*$""")
    private val keyHeading = Regex("""^\s*(?:answer\s*keys?|answers|solutions)\s*:?\s*$""", RegexOption.IGNORE_CASE)
    private val keyPair = Regex("""(\d{1,3})\s*[-.):]?\s*\(?([A-Da-d])\)?""")

    private class Builder(val number: String, stem: String, val page: Int) {
        val text = StringBuilder(stem)
        val opts = mutableListOf<String>()
        var answer: String? = null
        var expl: StringBuilder? = null
        var mode = 0 // 0 stem, 1 option, 2 explanation
    }

    fun extract(text: String): List<ParsedQuestion> {
        val pages = text.split('\u000c')
        val multi = pages.size > 1
        val out = mutableListOf<ParsedQuestion>()
        val key = mutableMapOf<String, MutableList<String>>()
        var cur: Builder? = null

        fun flush() {
            val b = cur ?: return
            cur = null
            val t = b.text.toString().trim()
            val valid = b.opts.size >= 2 || t.endsWith("?") || t.contains("____")
            if (valid) {
                out.add(
                    ParsedQuestion(
                        number = b.number,
                        text = t,
                        options = b.opts.toList(),
                        answer = b.answer,
                        answerSource = if (b.answer != null) "Original answer in source" else "none",
                        explanation = b.expl?.toString()?.trim()?.ifBlank { null },
                        page = b.page
                    )
                )
            }
        }

        for ((pi, pg) in pages.withIndex()) {
            val page = if (multi) pi + 1 else 0
            for (raw in pg.lines()) {
                val line = raw.trim()
                if (line.isEmpty()) continue

                if (keyHeading.matches(line)) {
                    flush()
                    continue
                }
                if (keyWhole.matches(line)) {
                    keyPair.findAll(line).forEach {
                        key.getOrPut(it.groupValues[1]) { mutableListOf() }.add(it.groupValues[2].uppercase())
                    }
                    continue
                }
                val c = cur
                val a = ans.matchEntire(line)
                if (a != null && c != null) {
                    c.answer = a.groupValues[1].uppercase()
                    c.mode = 0
                    continue
                }
                val e = expl.matchEntire(line)
                if (e != null && c != null) {
                    c.expl = StringBuilder(e.groupValues[1])
                    c.mode = 2
                    continue
                }
                val q = qStart.matchEntire(line)
                if (q != null && !(c != null && c.mode == 2 && c.opts.isEmpty())) {
                    flush()
                    cur = Builder(q.groupValues[1], q.groupValues[2], page)
                    continue
                }
                val o = opt.matchEntire(line)
                if (o != null && c != null && c.mode != 2) {
                    c.opts.add("${o.groupValues[1].uppercase()}. ${o.groupValues[2]}")
                    c.mode = 1
                    continue
                }
                if (c != null) {
                    when (c.mode) {
                        0 -> c.text.append(' ').append(line)
                        1 -> if (c.opts.isNotEmpty()) c.opts[c.opts.size - 1] = c.opts.last() + " " + line
                        2 -> c.expl?.append(' ')?.append(line)
                    }
                }
            }
        }
        flush()

        // Apply a same-document answer key only when the mapping is unambiguous.
        return out.map { q ->
            val k = key[q.number]
            if (q.answer == null && k != null && k.size == 1 && out.count { it.number == q.number } == 1) {
                q.copy(answer = k[0], answerSource = "Answer key in same document")
            } else q
        }
    }
}
