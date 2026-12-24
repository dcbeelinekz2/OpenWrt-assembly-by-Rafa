package com.example.data.remote

import com.example.data.model.AsuBuildRequest
import com.example.data.model.AsuBuildResponse
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Url

interface OpenWrtApiService {
    @GET
    suspend fun getRawJson(@Url url: String): Response<ResponseBody>

    @POST
    suspend fun submitBuild(
        @Url url: String,
        @Body request: AsuBuildRequest,
    ): Response<AsuBuildResponse>

    @GET
    suspend fun getBuildStatus(@Url url: String): Response<AsuBuildResponse>
}
