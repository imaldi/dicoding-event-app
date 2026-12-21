package com.imaldi.dicoding_event_app.data.repository

import com.imaldi.dicoding_event_app.data.Result
import com.imaldi.dicoding_event_app.data.local.entity.FavoriteEventEntity
import com.imaldi.dicoding_event_app.data.local.entity.toFavoriteEntity
import com.imaldi.dicoding_event_app.data.local.room.FavoriteEventDao
import com.imaldi.dicoding_event_app.data.remote.response.EventItem
import com.imaldi.dicoding_event_app.data.remote.retrofit.ApiService
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException

class EventRepository private constructor(
    private val apiService: ApiService,
    private val favoriteDao: FavoriteEventDao
) {
    suspend fun getEvents(active: Int, limit: Int? = null): Result<List<EventItem>> {
        return safeApiCall {
            val response = apiService.getEvents(active = active, limit = limit)
            if (response.error) {
                Result.Error(response.message.ifBlank { "Failed to load events" })
            } else {
                Result.Success(response.listEvents)
            }
        }
    }

    suspend fun getEventDetail(id: Int): Result<EventItem> {
        return safeApiCall {
            val response = apiService.getEventDetail(id)
            val event = response.event
            if (response.error || event == null) {
                Result.Error(response.message.ifBlank { "Event details not found" })
            } else {
                Result.Success(event)
            }
        }
    }

    fun getFavoriteEvents(): Flow<List<FavoriteEventEntity>> = favoriteDao.getFavoriteEvents()

    fun isFavoriteEvent(eventId: Int): Flow<Boolean> = favoriteDao.isFavorite(eventId)

    suspend fun addFavorite(event: EventItem) {
        favoriteDao.insertFavorite(event.toFavoriteEntity())
    }

    suspend fun removeFavorite(eventId: Int) {
        favoriteDao.deleteFavoriteById(eventId)
    }

    private suspend fun <T> safeApiCall(block: suspend () -> Result<T>): Result<T> {
        return try {
            block()
        } catch (e: IOException) {
            Result.Error("No internet connection. Please check your network and try again.")
        } catch (e: HttpException) {
            Result.Error("Server error (${e.code()}). Please try again later.")
        } catch (e: Exception) {
            Result.Error(e.localizedMessage ?: "An unexpected error occurred.")
        }
    }

    companion object {
        @Volatile
        private var instance: EventRepository? = null

        fun getInstance(
            apiService: ApiService,
            favoriteDao: FavoriteEventDao
        ): EventRepository =
            instance ?: synchronized(this) {
                instance ?: EventRepository(apiService, favoriteDao).also { instance = it }
            }
    }
}
