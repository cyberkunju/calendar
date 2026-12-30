package com.bharatcalendar.news

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class NewsMessage(
    val id: String,
    val title: String,
    val body: String,
    val day: String? = null,
    val link: String? = null,
    val image: String? = null,
    val expires: Long = 0
)

@Serializable
private data class NewsFeed(val messages: List<NewsMessage> = emptyList())

private val json = Json { ignoreUnknownKeys = true }

/** An empty answer means nothing has been sent; anything unreadable throws and is ignored. */
internal fun parseFeed(text: String): List<NewsMessage> =
    if (text.isBlank()) emptyList() else json.decodeFromString<NewsFeed>(text).messages

internal fun isHttps(address: String): Boolean = address.startsWith("https://", ignoreCase = true)

internal data class NewsToShow(val show: List<NewsMessage>, val seen: Set<String>)

/** Most notifications raised by one check, so a backlog never floods the phone. */
private const val AT_ONCE = 3

/**
 * Decides what to raise from a feed listed newest first.
 *
 * [seen] is null the first time the feed is read: what is already there is old news to a new
 * install. [now] is in seconds.
 */
internal fun sortOut(messages: List<NewsMessage>, seen: Set<String>?, now: Long): NewsToShow {
    val ids = messages.map { it.id }.toSet()
    if (seen == null) return NewsToShow(emptyList(), ids)
    val show = messages
        .filter { it.id !in seen && it.expires > now }
        .take(AT_ONCE)
        .reversed() // Oldest first, so the newest ends up on top.
    // Only ids still in the feed are worth remembering.
    return NewsToShow(show, ids)
}
