package me.hirarkipratama.starter.core.base

import com.google.gson.annotations.SerializedName

data class BaseResponse(
    @SerializedName("message")
    val message: String?,

    @SerializedName("status")
    val status: Int?,
)