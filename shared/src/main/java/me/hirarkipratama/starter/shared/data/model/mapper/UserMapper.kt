package me.hirarkipratama.starter.shared.data.model.mapper

import me.hirarkipratama.starter.shared.data.model.response.UserResponse
import me.hirarkipratama.starter.shared.data.model.viewparam.UserViewParam
import me.hirarkipratama.starter.shared.utils.mapper.ViewParamMapper

object UserMapper : ViewParamMapper<UserResponse, UserViewParam> {
    override fun toViewParam(dataObject: UserResponse?): UserViewParam = UserViewParam(
        email = dataObject?.email.orEmpty(),
        birthdate = dataObject?.birthdate.orEmpty(),
        gender = dataObject?.gender ?: -1,
        id = dataObject?.id ?: -1,
        username = dataObject?.username.orEmpty()
    )
}