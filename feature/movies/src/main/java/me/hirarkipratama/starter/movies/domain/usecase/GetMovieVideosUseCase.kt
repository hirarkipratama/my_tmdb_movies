package me.hirarkipratama.starter.movies.domain.usecase

import me.hirarkipratama.starter.movies.data.repository.MovieRepository
import me.hirarkipratama.starter.movies.domain.model.MovieVideo

class GetMovieVideosUseCase(private val repository: MovieRepository) {
    suspend operator fun invoke(movieId: Int, language: String = "en-US") = repository.getMovieVideos(movieId, language)

    fun selectTrailer(videos: List<MovieVideo>): MovieVideo? {
        val candidates = videos.filter { video ->
            video.site.equals("YouTube", ignoreCase = true) && isValidYouTubeKey(video.key)
        }
        return candidates.firstOrNull {
            it.official && it.type.equals("Trailer", ignoreCase = true)
        } ?: candidates.firstOrNull { it.type.equals("Trailer", ignoreCase = true) }
        ?: candidates.firstOrNull { it.type.equals("Teaser", ignoreCase = true) }
        ?: candidates.firstOrNull()
    }

    fun isValidYouTubeKey(key: String): Boolean =
        key.trim().isNotEmpty() && key.trim().matches(Regex("[A-Za-z0-9_-]+"))

    fun thumbnailUrl(video: MovieVideo): String =
        "https://i.ytimg.com/vi/${video.key.trim()}/hqdefault.jpg"

    fun watchUrl(video: MovieVideo): String =
        "https://www.youtube.com/watch?v=${video.key.trim()}"
}
