package ua.kpi.tv33.tes.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import ua.kpi.tv33.tes.data.remote.model.AuthResponse
import ua.kpi.tv33.tes.data.remote.model.LoginRequest
import ua.kpi.tv33.tes.data.remote.model.PowerUnit

interface TesApiService {
    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @GET("units")
    suspend fun getUnits(@Header("Authorization") token: String): Response<List<PowerUnit>>
}
