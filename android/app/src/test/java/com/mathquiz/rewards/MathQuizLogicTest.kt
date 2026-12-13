package com.mathquiz.rewards

import com.mathquiz.rewards.data.local.TokenManager
import org.junit.Assert.assertEquals
import org.junit.Test

class MathQuizLogicTest {
    @Test
    fun normalizeUrl_appendsTrailingSlashAndHttpScheme() {
        assertEquals("http://127.0.0.1:3000/", TokenManager.normalizeUrl("127.0.0.1:3000"))
        assertEquals("https://api.example.com/", TokenManager.normalizeUrl("https://api.example.com"))
    }
}
