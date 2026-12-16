package com.nestly.kost.api

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface ApiService {

    @GET("penyewa.php")
    fun getPenghuni(
        @Query("search") search: String? = null
    ): Call<PenghuniResponse>

    @GET("penyewa.php")
    fun getDetailPenghuni(
        @Query("id") id: Int
    ): Call<PenghuniResponse>

    @POST("penyewa.php")
    fun tambahPenghuni(
        @Body data: Penghuni
    ): Call<PenghuniResponse>

    @PUT("penyewa.php")
    fun updatePenghuni(
        @Body data: Penghuni
    ): Call<PenghuniResponse>

    @DELETE("penyewa.php")
    fun deletePenghuni(
        @Query("id") id: Int
    ): Call<PenghuniResponse>
}