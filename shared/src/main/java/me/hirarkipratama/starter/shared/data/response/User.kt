package me.hirarkipratama.starter.shared.data.response

import com.google.gson.annotations.SerializedName

data class User(

    @field:SerializedName("user_name")
    val userName: String,

    @field:SerializedName("user_email")
    val userEmail: String,

    @field:SerializedName("sales_code")
    val salesCode: String,

    @field:SerializedName("role")
    val role: String,

    @field:SerializedName("photo")
    val photo: String,

    )