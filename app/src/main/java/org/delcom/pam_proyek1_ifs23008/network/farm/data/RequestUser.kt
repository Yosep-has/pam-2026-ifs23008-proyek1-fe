package org.delcom.pam_proyek1_ifs23008.network.farm.data

import com.google.gson.annotations.SerializedName

data class RequestUserChange(
    @SerializedName("name") val name: String,
    @SerializedName("username") val username: String
)

data class RequestUserChangePassword(
    @SerializedName("newPassword") val newPassword: String,
    @SerializedName("password") val password: String
)
