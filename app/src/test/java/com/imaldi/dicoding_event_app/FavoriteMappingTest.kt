package com.imaldi.dicoding_event_app

import com.imaldi.dicoding_event_app.data.local.entity.toEventItem
import com.imaldi.dicoding_event_app.data.local.entity.toFavoriteEntity
import com.imaldi.dicoding_event_app.data.remote.response.EventItem
import org.junit.Assert.assertEquals
import org.junit.Test

class FavoriteMappingTest {

    @Test
    fun eventItem_mapsToFavoriteEntityAndBack() {
        val original = EventItem(
            id = 42,
            name = "Android Dev Summit",
            summary = "Annual Android conference",
            imageLogo = "https://example.com/logo.png",
            mediaCover = "https://example.com/cover.png",
            ownerName = "Dicoding Indonesia",
            beginTime = "2026-12-25 10:00:00"
        )

        val entity = original.toFavoriteEntity()
        val mappedBack = entity.toEventItem()

        assertEquals(original.id, mappedBack.id)
        assertEquals(original.name, mappedBack.name)
        assertEquals(original.summary, mappedBack.summary)
        assertEquals(original.imageLogo, mappedBack.imageLogo)
        assertEquals(original.mediaCover, mappedBack.mediaCover)
        assertEquals(original.ownerName, mappedBack.ownerName)
        assertEquals(original.beginTime, mappedBack.beginTime)
    }
}
