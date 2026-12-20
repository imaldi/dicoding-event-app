package com.imaldi.dicoding_event_app.data.remote.retrofit

import com.imaldi.dicoding_event_app.data.remote.response.DetailEventResponse
import com.imaldi.dicoding_event_app.data.remote.response.EventResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("events")
    suspend fun getEvents(
        @Query("active") active: Int,
        @Query("limit") limit: Int? = null
    ): EventResponse

    @GET("events/{id}")
    suspend fun getEventDetail(
        @Path("id") id: Int
    ): DetailEventResponse
}
