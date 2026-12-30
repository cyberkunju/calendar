package com.bharatcalendar

import com.bharatcalendar.news.NewsMessage
import com.bharatcalendar.news.isHttps
import com.bharatcalendar.news.parseFeed
import com.bharatcalendar.news.sortOut
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NewsFeedTest {

    private fun message(id: String, expires: Long = 2_000) = NewsMessage(id, "t", "b", expires = expires)

    @Test
    fun `reads the file the admin page writes`() {
        val text = """{"messages":[{"id":"1","title":"ஓணம்","body":"b","day":"2027-09-12","link":null,
            "image":null,"sent":1,"expires":99}]}"""
        val first = parseFeed(text).single()
        assertEquals("ஓணம்", first.title)
        assertEquals("2027-09-12", first.day)
        assertEquals(null, first.link)
    }

    @Test
    fun `an empty answer is an empty feed`() {
        assertTrue(parseFeed("").isEmpty())
        assertTrue(parseFeed("{\"messages\":[]}").isEmpty())
    }

    @Test
    fun `a new install does not replay old messages`() {
        val result = sortOut(listOf(message("2"), message("1")), seen = null, now = 1_000)
        assertTrue(result.show.isEmpty())
        assertEquals(setOf("1", "2"), result.seen)
    }

    @Test
    fun `only unseen and unexpired messages are shown, oldest first`() {
        val feed = listOf(message("4"), message("3", expires = 500), message("2"), message("1"))
        val result = sortOut(feed, seen = setOf("1"), now = 1_000)
        assertEquals(listOf("2", "4"), result.show.map { it.id })
        assertEquals(setOf("1", "2", "3", "4"), result.seen)
    }

    @Test
    fun `a backlog raises at most three`() {
        val feed = (10 downTo 1).map { message("$it") }
        assertEquals(listOf("8", "9", "10"), sortOut(feed, seen = emptySet(), now = 1_000).show.map { it.id })
    }

    @Test
    fun `an empty first read still counts, so the next message is shown`() {
        val first = sortOut(emptyList(), seen = null, now = 1_000)
        val next = sortOut(listOf(message("1")), first.seen, now = 1_000)
        assertEquals(listOf("1"), next.show.map { it.id })
    }

    @Test
    fun `only https addresses are used`() {
        assertTrue(isHttps("https://thekextimes.com/a.png"))
        assertFalse(isHttps("http://thekextimes.com/a.png"))
        assertFalse(isHttps("javascript:alert(1)"))
    }
}
