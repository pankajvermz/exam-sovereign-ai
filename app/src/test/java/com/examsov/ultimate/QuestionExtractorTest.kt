package com.examsov.ultimate

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class QuestionExtractorTest {
    private val sample = """
        1. Who is known as the Father of the Indian Constitution?
        A. Mahatma Gandhi
        B. B. R. Ambedkar
        C. Jawaharlal Nehru
        D. Sardar Patel
        Answer: B
        Explanation: Dr. Ambedkar chaired the Drafting Committee.

        2. The Preamble was amended by which Amendment?
        (a) 42nd
        (b) 44th
        (c) 52nd
        (d) 61st

        3. Which article deals with Right to Equality?
        A) Article 14
        B) Article 19
        C) Article 21
        D) Article 32
        @@PAGE@@
        Answer Key
        2-A 3-A
    """.trimIndent().replace("@@PAGE@@", "\u000c")

    @Test fun extractsAllThreeQuestions() {
        assertEquals(3, QuestionExtractor.extract(sample).size)
    }

    @Test fun preservesWordingAndInlineAnswer() {
        val q = QuestionExtractor.extract(sample)[0]
        assertEquals("Who is known as the Father of the Indian Constitution?", q.text)
        assertEquals(4, q.options.size)
        assertEquals("B", q.answer)
        assertEquals("Original answer in source", q.answerSource)
        assertNotNull(q.explanation)
    }

    @Test fun appliesAnswerKeyAndKeepsPageInfo() {
        val qs = QuestionExtractor.extract(sample)
        assertEquals("A", qs[1].answer)
        assertEquals("Answer key in same document", qs[1].answerSource)
        assertEquals("A", qs[2].answer)
        assertEquals(1, qs[0].page)
    }

    @Test fun neverInventsAnswers() {
        val qs = QuestionExtractor.extract("1. What is 2+2?\nA. 3\nB. 4\nC. 5\nD. 6")
        assertEquals(1, qs.size)
        assertNull(qs[0].answer)
        assertEquals("none", qs[0].answerSource)
    }
}
