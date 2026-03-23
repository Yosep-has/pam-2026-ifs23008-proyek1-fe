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

interface IFarmRepository {

    suspend fun postRegister(request: RequestAuthRegister): ResponseMessage<ResponseAuthRegister?>
    suspend fun postLogin(request: RequestAuthLogin): ResponseMessage<ResponseAuthLogin?>
    suspend fun postLogout(request: RequestAuthLogout): ResponseMessage<String?>
    suspend fun postRefreshToken(request: RequestAuthRefreshToken): ResponseMessage<ResponseAuthLogin?>

    suspend fun getUserMe(authToken: String): ResponseMessage<ResponseUser?>
    suspend fun putUserMe(authToken: String, request: RequestUserChange): ResponseMessage<String?>
    suspend fun putUserMePassword(authToken: String, request: RequestUserChangePassword): ResponseMessage<String?>
    suspend fun putUserMePhoto(authToken: String, file: MultipartBody.Part): ResponseMessage<String?>

    suspend fun getFarms(
        authToken: String,
        search: String? = null,
        filter: String? = "all"
    ): ResponseMessage<ResponseFarms?>

    suspend fun postFarm(authToken: String, request: RequestFarm): ResponseMessage<ResponseFarmAdd?>
    suspend fun getFarmById(authToken: String, farmId: String): ResponseMessage<ResponseFarm?>
    suspend fun putFarm(authToken: String, farmId: String, request: RequestFarm): ResponseMessage<String?>
    suspend fun putFarmCover(authToken: String, farmId: String, file: MultipartBody.Part): ResponseMessage<String?>
    suspend fun deleteFarm(authToken: String, farmId: String): ResponseMessage<String?>
}