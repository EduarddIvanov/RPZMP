package ua.kpi.tv33.solar.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import ua.kpi.tv33.solar.data.model.AuthResponse
import ua.kpi.tv33.solar.data.model.LoginRequest
import ua.kpi.tv33.solar.data.model.SolarForecast
import ua.kpi.tv33.solar.data.model.SolarStation

// Опис REST API для Retrofit. Захищені запити вимагають заголовок Authorization.
interface SolarApiService {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    @GET("stations")
    suspend fun getStations(@Header("Authorization") token: String): Response<List<SolarStation>>

    @GET("stations/{id}/forecasts")
    suspend fun getForecasts(
        @Header("Authorization") token: String,
        @Path("id") stationId: Int,
    ): Response<List<SolarForecast>>
}
