package me.hirarkipratama.starter.core.exception

class ApiErrorException(
    override val message: String? = null,
    val httpCode: Int? = null
) : Exception()