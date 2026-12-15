package me.hirarkipratama.starter.shared.repository


import me.hirarkipratama.starter.core.base.BaseRepository

open class Repository : BaseRepository() {
    override fun <T> getErrorMessageFromApi(response: T): String {
        return   ""
    }
}