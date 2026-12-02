package com.example.contactbook.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ContactApi {
    @GET("users")
    suspend fun getContacts(): List<ContactDto>

    @POST("users")
    suspend fun createContact(@Body body: ContactDto): ContactDto

    @PUT("users/{id}")
    suspend fun updateContact(@Path("id") id: Int, @Body body: ContactDto): ContactDto

    @DELETE("users/{id}")
    suspend fun deleteContact(@Path("id") id: Int)
}
