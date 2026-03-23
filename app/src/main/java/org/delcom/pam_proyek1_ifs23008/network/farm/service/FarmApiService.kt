package org.delcom.pam_proyek1_ifs23008.network.farm.service

import okhttp3.MultipartBody
import org.delcom.pam_proyek1_ifs23008.network.data.ResponseMessage
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestAuthLogin
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestAuthLogout
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestAuthRefreshToken
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestAuthRegister
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestFarm
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestUserChange
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestUserChangePassword
import org.delcom.pam_proyek1_ifs23008.network.farm.data.ResponseAuthLogin
import org.delcom.pam_proyek1_ifs23008.network.farm.data.ResponseAuthRegister
import org.delcom.pam_proyek1_ifs23008.network.farm.data.ResponseFarm
import org.delcom.pam_proyek1_ifs23008.network.farm.data.ResponseFarmAdd
import org.delcom.pam_proyek1_ifs23008.network.farm.data.ResponseFarms
import org.delcom.pam_proyek1_ifs23008.network.farm.data.ResponseUser
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface FarmApiService {

    @POST("auth/register")
    suspend fun postRegister(@Body request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?>

    @POST("auth/login")
    suspend fun postLogin(@Body request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?>

    @POST("auth/logout")
    suspend fun postLogout(@Body request: RequestAuthLogout): ResponseMessage<String?>

    @POST("auth/refresh-token")
    suspend fun postRefreshToken(@Body request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?>

    @GET("users/me")
    suspend fun getUserMe(@Header("Authorization") authToken: String): ResponseMessage<ResponseUser?>

    @PUT("users/me")
    suspend fun putUserMe(
        @Header("Authorization") authToken: String,
        @Body request: RequestUserChange
    ): ResponseMessage<String?>

    @PUT("users/me/password")
    suspend fun putUserMePassword(
        @Header("Authorization") authToken: String,
        @Body request: RequestUserChangePassword
    ): ResponseMessage<String?>

    @Multipart
    @PUT("users/me/photo")
    suspend fun putUserMePhoto(
        @Header("Authorization") authToken: String,
        @Part file: MultipartBody.Part
    ): ResponseMessage<String?>

    @GET("farms")
    suspend fun getFarms(
        @Header("Authorization") authToken: String,
        @Query("search") search: String? = null,
        @Query("filter") filter: String? = "all"
    ): ResponseMessage<ResponseFarms?>

    @POST("farms")
    suspend fun postFarm(
        @Header("Authorization") authToken: String,
        @Body request: RequestFarm
    ): ResponseMessage<ResponseFarmAdd?>

    @GET("farms/{farmId}")
    suspend fun getFarmById(
        @Header("Authorization") authToken: String,
        @Path("farmId") farmId: String
    ): ResponseMessage<ResponseFarm?>

    @PUT("farms/{farmId}")
    suspend fun putFarm(
        @Header("Authorization") authToken: String,
        @Path("farmId") farmId: String,
        @Body request: RequestFarm
    ): ResponseMessage<String?>

    @Multipart
    @PUT("farms/{farmId}/cover")
    suspend fun putFarmCover(
        @Header("Authorization") authToken: String,
        @Path("farmId") farmId: String,
        @Part file: MultipartBody.Part
    ): ResponseMessage<String?>

    @DELETE("farms/{farmId}")
    suspend fun deleteFarm(
        @Header("Authorization") authToken: String,
        @Path("farmId") farmId: String
    ): ResponseMessage<String?>
}