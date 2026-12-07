package service

import model.Movie
import persistence.Serializer
import utils.isHit

/**
 * This class manages a list of movies and provides functionality for adding, updating, deleting,
 * searching and filtering movies into hits and flops. It uses a [Serializer] to load and store
 * the movies persistently.
 *
 * @property serializer A serializer instance for reading and writing the movies.
 * @constructor Initializes the MovieService with the specified [serializerType].
 */
class MovieService(serializerType: Serializer) {

    private var serializer: Serializer = serializerType

    private var movies = ArrayList<Movie>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    /**
     * Adds a new [Movie] to the list and gives it a unique id.
     *
     * @param movie The [Movie] to be added.
     * @return `true` if the movie was added, `false` if a movie with the same title already exists.
     */
    fun addMovie(movie: Movie): Boolean {
        if (titleExists(movie.title, -1)) {
            return false
        }
        movie.id = getId()
        movies.add(movie)
        return true
    }

    /**
     * Returns all the movies.
     *
     * @return The list of all [Movie] objects.
     */
    fun getMovies(): List<Movie> {
        return movies
    }

    /**
     * Finds a movie by its id.
     *
     * @param id The id of the movie.
     * @return The [Movie] if found, otherwise `null`.
     */
    fun findMovieById(id: Int): Movie? {
        return movies.find { it.id == id }
    }

    /**
     * Replaces the movie with the given id.
     *
     * @param id The id of the movie to update.
     * @param updated The new [Movie] details.
     * @return `true` if updated, `false` if the id is not found or the title belongs to another movie.
     */
    fun updateMovie(id: Int, updated: Movie): Boolean {
        val index = movies.indexOfFirst { it.id == id }
        if (index == -1 || titleExists(updated.title, id)) {
            return false
        }
        updated.id = id
        movies[index] = updated
        return true
    }

    /**
     * Deletes the movie with the given id.
     *
     * @param id The id of the movie to delete.
     * @return `true` if a movie was deleted, `false` otherwise.
     */
    fun deleteMovie(id: Int): Boolean {
        return movies.removeIf { it.id == id }
    }

    /**
     * Searches the movies by title, ignoring case.
     *
     * @param content The text to look for in the title.
     * @return The list of matching movies.
     */
    fun searchMoviesByTitle(content: String) = movies
        .filter { movie -> movie.title.contains(content, ignoreCase = true) }

    /**
     * Returns the movies that earned at least twice their budget.
     *
     * @return The list of hit movies.
     */
    fun getHits() = movies.filter { movie -> isHit(movie.budget, movie.boxOffice) }

    /**
     * Returns the movies that earned less than twice their budget.
     *
     * @return The list of flop movies.
     */
    fun getFlops() = movies.filter { movie -> !isHit(movie.budget, movie.boxOffice) }

    /** Returns the number of movies. */
    fun numberOfMovies() = movies.size

    /** Returns the number of hit movies. */
    fun numberOfHits() = getHits().size

    /** Returns the number of flop movies. */
    fun numberOfFlops() = getFlops().size

    /** Returns the total budget of all movies. */
    fun totalBudget(): Double {
        var total = 0.0
        for (movie in movies) {
            total += movie.budget
        }
        return total
    }

    /** Returns the total box office of all movies. */
    fun totalBoxOffice(): Double {
        var total = 0.0
        for (movie in movies) {
            total += movie.boxOffice
        }
        return total
    }

    private fun titleExists(title: String, ignoreId: Int): Boolean {
        return movies.any { it.id != ignoreId && it.title.equals(title, ignoreCase = true) }
    }

    /**
     * Loads the movies from the file using the [Serializer].
     */
    fun load() {
        val array = serializer.read(Array<Movie>::class.java)
        movies = array.toCollection(ArrayList())
        for (movie in movies) {
            if (movie.id >= lastId) {
                lastId = movie.id + 1
            }
        }
    }

    /**
     * Stores the movies to the file using the [Serializer].
     */
    fun store() {
        serializer.write(movies)
    }
}