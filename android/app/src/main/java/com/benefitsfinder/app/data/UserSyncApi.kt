package com.benefitsfinder.app.data

import com.benefitsfinder.app.data.model.AnonymousUserResponse
import com.benefitsfinder.app.data.model.RemoteUserPreferences
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface UserSyncApi {
    @POST("v1/users/anonymous")
    suspend fun createAnonymousUser(): AnonymousUserResponse

    @GET("v1/users/me/preferences")
    suspend fun getPreferences(): RemoteUserPreferences

    @PUT("v1/users/me/preferences")
    suspend fun savePreferences(@Body preferences: RemoteUserPreferences): RemoteUserPreferences
}
