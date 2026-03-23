package org.delcom.pam_proyek1_ifs23008.network.farm.data

import com.google.gson.annotations.SerializedName

data class ResponseFarms(
    @SerializedName("farms") val farms: List<ResponseFarmData> = emptyList()
)

data class ResponseFarm(
    @SerializedName("farm") val farm: ResponseFarmData
)

data class ResponseFarmData(
    @SerializedName("id") val id: String = "",
    @SerializedName("userId") val userId: String = "",
    @SerializedName("title") val title: String = "",
    @SerializedName("description") val description: String = "",
    @SerializedName("isDone") val isDone: Boolean = false,
    @SerializedName("cover") val cover: String? = null,
    @SerializedName("urlCover") val urlCover: String = "",
    @SerializedName("lastVaccinationDate") val lastVaccinationDate: String? = null,
    @SerializedName("createdAt") val createdAt: String = "",
    @SerializedName("updatedAt") var updatedAt: String = ""
)

data class ResponseFarmAdd(
    @SerializedName("farmId") val farmId: String = ""
)