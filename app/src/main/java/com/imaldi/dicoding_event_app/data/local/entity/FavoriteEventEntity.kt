package com.imaldi.dicoding_event_app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.imaldi.dicoding_event_app.data.remote.response.EventItem

@Entity(tableName = "favorite_events")
data class FavoriteEventEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val summary: String = "",
    val imageLogo: String = "",
    val mediaCover: String = "",
    val ownerName: String = "",
    val beginTime: String = ""
)

fun EventItem.toFavoriteEntity(): FavoriteEventEntity = FavoriteEventEntity(
    id = id,
    name = name,
    summary = summary,
    imageLogo = imageLogo,
    mediaCover = mediaCover,
    ownerName = ownerName,
    beginTime = beginTime
)

fun FavoriteEventEntity.toEventItem(): EventItem = EventItem(
    id = id,
    name = name,
    summary = summary,
    imageLogo = imageLogo,
    mediaCover = mediaCover,
    ownerName = ownerName,
    beginTime = beginTime
)
