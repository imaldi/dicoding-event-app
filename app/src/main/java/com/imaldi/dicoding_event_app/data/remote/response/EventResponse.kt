package com.imaldi.dicoding_event_app.data.remote.response

import com.google.gson.annotations.SerializedName

data class EventResponse(
    @field:SerializedName("error")
    val error: Boolean,

    @field:SerializedName("message")
    val message: String,

    @field:SerializedName("listEvents")
    val listEvents: List<EventItem> = emptyList()
)

data class DetailEventResponse(
    @field:SerializedName("error")
    val error: Boolean,

    @field:SerializedName("message")
    val message: String,

    @field:SerializedName("event")
    val event: EventItem? = null
)

data class EventItem(
    @field:SerializedName("id")
    val id: Int,

    @field:SerializedName("name")
    val name: String,

    @field:SerializedName("summary")
    val summary: String = "",

    @field:SerializedName("description")
    val description: String = "",

    @field:SerializedName("imageLogo")
    val imageLogo: String = "",

    @field:SerializedName("mediaCover")
    val mediaCover: String = "",

    @field:SerializedName("category")
    val category: String = "",

    @field:SerializedName("ownerName")
    val ownerName: String = "",

    @field:SerializedName("cityName")
    val cityName: String = "",

    @field:SerializedName("quota")
    val quota: Int = 0,

    @field:SerializedName("registrants")
    val registrants: Int = 0,

    @field:SerializedName("beginTime")
    val beginTime: String = "",

    @field:SerializedName("endTime")
    val endTime: String = "",

    @field:SerializedName("link")
    val link: String = ""
) {
    val remainingQuota: Int
        get() = (quota - registrants).coerceAtLeast(0)
}
