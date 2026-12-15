package me.hirarkipratama.starter.movies.data.remote

object TmdbImageUrl {
    fun build(baseUrl: String, path: String?, size: String = "w500"): String? {
        if (path.isNullOrBlank()) return null
        return "${baseUrl.trimEnd('/')}/$size/${path.trimStart('/')}"
    }
}
