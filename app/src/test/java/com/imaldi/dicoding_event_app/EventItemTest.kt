package com.imaldi.dicoding_event_app

import com.imaldi.dicoding_event_app.data.remote.response.EventItem
import org.junit.Assert.assertEquals
import org.junit.Test

class EventItemTest {

    @Test
    fun remainingQuota_returnsDifferenceWhenQuotaExceedsRegistrants() {
        val event = EventItem(id = 1, name = "DevCoach", quota = 100, registrants = 35)
        assertEquals(65, event.remainingQuota)
    }

    @Test
    fun remainingQuota_returnsZeroWhenFullOrOverRegistered() {
        val fullEvent = EventItem(id = 2, name = "Full Event", quota = 50, registrants = 50)
        val overEvent = EventItem(id = 3, name = "Over Event", quota = 50, registrants = 60)
        assertEquals(0, fullEvent.remainingQuota)
        assertEquals(0, overEvent.remainingQuota)
    }
}
