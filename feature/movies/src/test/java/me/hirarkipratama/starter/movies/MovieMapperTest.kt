package me.hirarkipratama.starter.movies

import me.hirarkipratama.starter.movies.data.mapper.MovieMappers
import me.hirarkipratama.starter.movies.data.remote.dto.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MovieMapperTest {
    @Test fun mapsMovieAndNullsSafely() {
        val model = MovieMappers.movie(MovieDto(42, "Title", null, null, null, null, null))
        assertEquals(42, model.id)
        assertEquals("Title", model.title)
        assertEquals("", model.overview)
        assertEquals(0.0, model.voteAverage, 0.001)
    }

    @Test fun mapsOfficialTrailerFields() {
        val model = MovieMappers.video(VideoDto("v1", "youtube-key", "Trailer", "YouTube", "Trailer", true))
        assertEquals("youtube-key", model.key)
        assertTrue(model.official)
    }

    @Test fun mapsReviewRating() {
        val model = MovieMappers.review(ReviewDto(
            id = "r1", author = "Author", content = "Great", url = "https://example.com",
            createdAt = "2026-12-15T10:00:00.000Z", updatedAt = null,
            authorDetails = AuthorDetailsDto("user", 8.5, "/avatar.jpg"),
        ))
        assertEquals("Author", model.author)
        assertEquals(8.5, model.authorDetails.rating!!, 0.001)
    }

    @Test fun mapsCompleteMovieDetailAndNullsSafely() {
        val model = MovieMappers.detail(MovieDetailDto(
            id = 99,
            title = "Dune",
            overview = "",
            posterPath = null,
            backdropPath = null,
            releaseDate = null,
            voteAverage = null,
            runtime = null,
            genres = null,
            tagline = null,
            voteCount = null,
            originalLanguage = null,
            productionCompanies = null,
        ))
        assertEquals(99, model.id)
        assertEquals("", model.overview)
        assertEquals("", model.tagline)
        assertEquals(0, model.voteCount)
        assertEquals("", model.originalLanguage)
        assertEquals(0.0, model.voteAverage, 0.001)
        assertTrue(model.runtime == null)
        assertTrue(model.genres.isEmpty())
        assertTrue(model.productionCompanies.isEmpty())
    }
}
