package org.delcom.pam_proyek1_ifs23008.network.farm.data

import com.google.gson.annotations.SerializedName

data class ResponseAuthRegister(
    @SerializedName("userId") val userId: String = ""
)

data class ResponseAuthLogin(
    @SerializedName("authToken") val authToken: String,
    @SerializedName("refreshToken") val refreshToken: String
)
