package org.delcom.pam_proyek1_ifs23008.network.farm.service

import okhttp3.MultipartBody
import org.delcom.pam_proyek1_ifs23008.helper.SuspendHelper
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestAuthLogin
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestAuthLogout
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestAuthRefreshToken
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestAuthRegister
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestFarm
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestUserChange
import org.delcom.pam_proyek1_ifs23008.network.farm.data.RequestUserChangePassword

class FarmRepository(
    private val apiService: FarmApiService
) : IFarmRepository {

    override suspend fun postRegister(request: RequestAuthRegister) =
        SuspendHelper.safeApiCall { apiService.postRegister(request) }

    override suspend fun postLogin(request: RequestAuthLogin) =
        SuspendHelper.safeApiCall { apiService.postLogin(request) }

    override suspend fun postLogout(request: RequestAuthLogout) =
        SuspendHelper.safeApiCall { apiService.postLogout(request) }

    override suspend fun postRefreshToken(request: RequestAuthRefreshToken) =
        SuspendHelper.safeApiCall { apiService.postRefreshToken(request) }

    override suspend fun getUserMe(authToken: String) =
        SuspendHelper.safeApiCall { apiService.getUserMe("Bearer $authToken") }

    override suspend fun putUserMe(authToken: String, request: RequestUserChange) =
        SuspendHelper.safeApiCall { apiService.putUserMe("Bearer $authToken", request) }

    override suspend fun putUserMePassword(authToken: String, request: RequestUserChangePassword) =
        SuspendHelper.safeApiCall { apiService.putUserMePassword("Bearer $authToken", request) }

    override suspend fun putUserMePhoto(authToken: String, file: MultipartBody.Part) =
        SuspendHelper.safeApiCall { apiService.putUserMePhoto("Bearer $authToken", file) }

    override suspend fun getFarms(authToken: String, search: String?, filter: String?) =
        SuspendHelper.safeApiCall { apiService.getFarms("Bearer $authToken", search, filter ?: "all") }

    override suspend fun postFarm(authToken: String, request: RequestFarm) =
        SuspendHelper.safeApiCall { apiService.postFarm("Bearer $authToken", request) }

    override suspend fun getFarmById(authToken: String, farmId: String) =
        SuspendHelper.safeApiCall { apiService.getFarmById("Bearer $authToken", farmId) }

    override suspend fun putFarm(authToken: String, farmId: String, request: RequestFarm) =
        SuspendHelper.safeApiCall { apiService.putFarm("Bearer $authToken", farmId, request) }

    override suspend fun putFarmCover(authToken: String, farmId: String, file: MultipartBody.Part) =
        SuspendHelper.safeApiCall { apiService.putFarmCover("Bearer $authToken", farmId, file) }

    override suspend fun deleteFarm(authToken: String, farmId: String) =
        SuspendHelper.safeApiCall { apiService.deleteFarm("Bearer $authToken", farmId) }
}