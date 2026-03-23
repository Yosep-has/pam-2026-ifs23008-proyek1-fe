package org.delcom.pam_proyek1_ifs23008.network.farm.data

import com.google.gson.annotations.SerializedName

data class RequestFarm(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("isDone") val isDone: Boolean = false,
    @SerializedName("lastVaccinationDate") val lastVaccinationDate: String? = null
)
