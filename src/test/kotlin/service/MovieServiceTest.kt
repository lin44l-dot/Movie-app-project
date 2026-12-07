package service

import model.Movie
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.XMLSerializer
import java.io.File

class MovieServiceTest {

    private lateinit var hit1: Movie
    private lateinit var hit2: Movie
    private lateinit var flop1: Movie
    private lateinit var flop2: Movie
    private lateinit var extra: Movie
    private lateinit var emptyMovieService: MovieService
    private lateinit var populatedMovieService: MovieService

    @BeforeEach
    fun setUp() {
        hit1 = Movie(0, "Stormfall", 150.0, 620.0)
        hit2 = Movie(0, "Neon Nights", 40.0, 130.0)
        flop1 = Movie(0, "The Last Harbor", 60.0, 45.0)
        flop2 = Movie(0, "Paper Kings", 100.0, 120.0)
        extra = Movie(0, "The Quiet Road", 15.0, 70.0)

        // ISSUE: Using real XML files on disk causes I/O overhead and potential test pollution.
        // ISSUE: Notice that emptyMovieService uses "movies.xml" and populatedMovieService
        // uses "empty-movies.xml", which is counterintuitive and confusing.
        emptyMovieService = MovieService(XMLSerializer(File("movies.xml")))
        populatedMovieService = MovieService(XMLSerializer(File("empty-movies.xml")))

        populatedMovieService.addMovie(hit1)
        populatedMovieService.addMovie(hit2)
        populatedMovieService.addMovie(flop1)
        populatedMovieService.addMovie(flop2)
    }

    @AfterEach
    fun tearDown() {
        println("Test completed")
    }

    @Nested
    inner class AddMovies {

        @Test
        fun `add movie to an empty service increases size correctly`() {
            assertEquals(0, emptyMovieService.getMovies().size)
            assertTrue(emptyMovieService.addMovie(hit1))
            assertEquals(1, emptyMovieService.getMovies().size)
        }

        @Test
        fun `add movie to a populated service increases size correctly`() {
            assertEquals(4, populatedMovieService.getMovies().size)
            assertTrue(populatedMovieService.addMovie(extra))
            assertEquals(5, populatedMovieService.getMovies().size)
        }

        @Test
        fun `add movie assigns incrementing ids`() {
            // ISSUE: Hardcoded sequential IDs tightly couple tests to the exact insertion order.
            assertEquals(0, hit1.id)
            assertEquals(1, hit2.id)
            assertEquals(2, flop1.id)
            assertEquals(3, flop2.id)
        }

        @Test
        fun `add movie with a duplicate title is rejected ignoring case`() {
            assertFalse(populatedMovieService.addMovie(Movie(0, "STORMFALL", 10.0, 10.0)))
            assertEquals(4, populatedMovieService.numberOfMovies())
        }
    }

    @Nested
    inner class UpdateMovies {

        @Test
        fun `update movie returns false for an unknown id`() {
            assertFalse(populatedMovieService.updateMovie(99, Movie(0, "New", 1.0, 1.0)))
        }

        @Test
        fun `update movie replaces the details and keeps the id`() {
            assertTrue(populatedMovieService.updateMovie(1, Movie(0, "Neon Days", 50.0, 60.0)))
            val found = populatedMovieService.findMovieById(1)
            assertNotNull(found)
            assertEquals(1, found!!.id)
            assertEquals("Neon Days", found.title)
            assertEquals(50.0, found.budget)
        }

        @Test
        fun `update movie can keep its own title`() {
            assertTrue(populatedMovieService.updateMovie(1, Movie(0, "Neon Nights", 41.0, 130.0)))
        }

        @Test
        fun `update movie to another movie's title is rejected`() {
            assertFalse(populatedMovieService.updateMovie(1, Movie(0, "Stormfall", 41.0, 130.0)))
            assertEquals("Neon Nights", populatedMovieService.findMovieById(1)!!.title)
        }
    }

    @Nested
    inner class DeleteMovies {

        @Test
        fun `delete movie returns false when it does not exist`() {
            assertFalse(populatedMovieService.deleteMovie(99))
            assertFalse(emptyMovieService.deleteMovie(0))
            assertEquals(4, populatedMovieService.numberOfMovies())
        }

        @Test
        fun `delete movie returns true and removes it when it exists`() {
            assertTrue(populatedMovieService.deleteMovie(2))
            assertEquals(3, populatedMovieService.numberOfMovies())
            assertNull(populatedMovieService.findMovieById(2))
        }
    }

    @Nested
    inner class HitsAndFlops {

        @Test
        fun `hits are movies earning at least twice their budget`() {
            assertEquals(2, populatedMovieService.numberOfHits())
            assertTrue(populatedMovieService.getHits().containsAll(listOf(hit1, hit2)))
        }

        @Test
        fun `flops are movies earning under twice their budget`() {
            assertEquals(2, populatedMovieService.numberOfFlops())
            assertTrue(populatedMovieService.getFlops().containsAll(listOf(flop1, flop2)))
        }

        @Test
        fun `hits and flops are empty for an empty service`() {
            assertEquals(0, emptyMovieService.numberOfHits())
            assertEquals(0, emptyMovieService.numberOfFlops())
        }

        @Test
        fun `totals add up across all movies`() {
            assertEquals(350.0, populatedMovieService.totalBudget())
            assertEquals(915.0, populatedMovieService.totalBoxOffice())
            assertEquals(0.0, emptyMovieService.totalBudget())
        }
    }

    @Nested
    inner class SearchMovies {

        @Test
        fun `search finds matches ignoring case`() {
            val results = populatedMovieService.searchMoviesByTitle("the")
            assertEquals(1, results.size)
            assertEquals("The Last Harbor", results[0].title)
        }

        @Test
        fun `search returns empty when nothing matches`() {
            assertTrue(populatedMovieService.searchMoviesByTitle("zzz").isEmpty())
            assertTrue(emptyMovieService.searchMoviesByTitle("a").isEmpty())
        }
    }

    @Nested
    inner class EdgeCases {

        @Test
        fun `a movie earning exactly twice its budget is a hit`() {
            val boundary = Movie(0, "Boundary", 10.0, 20.0)
            emptyMovieService.addMovie(boundary)
            assertEquals(1, emptyMovieService.numberOfHits())
        }

        @Test
        fun `ids are not reused after a delete`() {
            populatedMovieService.deleteMovie(3)
            val another = Movie(0, "Another", 5.0, 5.0)
            populatedMovieService.addMovie(another)
            assertEquals(4, another.id)
        }

        @Test
        fun `find movie by id returns null when missing`() {
            assertNull(populatedMovieService.findMovieById(99))
            assertNull(emptyMovieService.findMovieById(0))
        }
    }

    @Nested
    inner class FindByTitle {

        @Test
        fun `find movie by title ignores case and surrounding spaces`() {
            assertEquals("Stormfall", populatedMovieService.findMovieByTitle("  stormFALL ")?.title)
        }

        @Test
        fun `find movie by title returns null when it is not in the data`() {
            assertNull(populatedMovieService.findMovieByTitle("Unknown Film"))
            assertNull(emptyMovieService.findMovieByTitle("Stormfall"))
        }

        @Test
        fun `find movie by title needs the full title`() {
            assertNull(populatedMovieService.findMovieByTitle("Storm"))
        }
    }
}