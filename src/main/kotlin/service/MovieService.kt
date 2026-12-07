package service

import model.Movie
import persistence.Serializer
import utils.isHit

/**
 * Service class responsible for managing [Movie] entities, handling in-memory CRUD operations,
 * uniqueness validation (preventing duplicate titles), financial metrics (hits and flops),
 * statistical aggregations, and coordinating with a [Serializer] for persistence.
 *
 * @property serializerType The underlying persistence mechanism (e.g., JSON or XML serializer) used to store movies.
 */
class MovieService(serializerType: Serializer) {

    // The active serializer instance used for load and store operations
    private var serializer: Serializer = serializerType

    // In-memory list holding the collection of movies
    private var movies = ArrayList<Movie>()

    // Tracks the last generated ID to ensure unique identifiers for new movies
    private var lastId = 0

    /**
     * Generates and returns a new unique identifier, incrementing the counter.
     */
    private fun getId(): Int = lastId++

    /**
     * Adds a new movie to the collection if a movie with the same title does not already exist.
     *
     * @param movie The [Movie] to add.
     * @return `true` if the movie was successfully added, or `false` if the title already exists.
     */
    fun addMovie(movie: Movie): Boolean {
        // Enforce unique movie titles (case-insensitive check)
        if (titleExists(movie.title, -1)) {
            return false
        }
        movie.id = getId()
        movies.add(movie)
        return true
    }

    /**
     * Returns a list of all currently stored movies.
     *
     * @return A [List] of [Movie] objects.
     */
    fun getMovies(): List<Movie> {
        return movies
    }

    /**
     * Finds and returns a movie by its unique identifier.
     *
     * @param id The unique identifier of the movie.
     * @return The matching [Movie], or `null` if no movie is found.
     */
    fun findMovieById(id: Int): Movie? {
        return movies.find { it.id == id }
    }

    /**
     * Finds and returns a movie by its title (trimmed and case-insensitive).
     *
     * @param title The title string to search for.
     * @return The matching [Movie], or `null` if no match exists.
     */
    fun findMovieByTitle(title: String): Movie? {
        return movies.find { it.title.equals(title.trim(), ignoreCase = true) }
    }

    /**
     * Updates an existing movie identified by its ID, ensuring the updated title doesn't conflict with other movies.
     *
     * @param id The ID of the movie to update.
     * @param updated A [Movie] object containing the updated information.
     * @return `true` if the update succeeded, or `false` if the ID wasn't found or the new title already exists.
     */
    fun updateMovie(id: Int, updated: Movie): Boolean {
        val index = movies.indexOfFirst { it.id == id }
        // Verify movie exists and the new title doesn't belong to another record
        if (index == -1 || titleExists(updated.title, id)) {
            return false
        }
        updated.id = id // Preserve the original ID
        movies[index] = updated
        return true
    }

    /**
     * Deletes a movie from the collection by its ID.
     *
     * @param id The ID of the movie to remove.
     * @return `true` if a movie was removed, `false` otherwise.
     */
    fun deleteMovie(id: Int): Boolean {
        return movies.removeIf { it.id == id }
    }

    /**
     * Searches for movies whose titles contain the specified query string (case-insensitive).
     *
     * @param content The search string to look for within movie titles.
     * @return A list of matching [Movie] objects.
     */
    fun searchMoviesByTitle(content: String) = movies
        .filter { movie -> movie.title.contains(content, ignoreCase = true) }

    /**
     * Filters and returns all movies categorized as financial hits based on budget and box office revenue.
     */
    fun getHits() = movies.filter { movie -> isHit(movie.budget, movie.boxOffice) }

    /**
     * Filters and returns all movies categorized as financial flops based on budget and box office revenue.
     */
    fun getFlops() = movies.filter { movie -> !isHit(movie.budget, movie.boxOffice) }

    /** Returns the total number of movies stored. */
    fun numberOfMovies() = movies.size

    /** Returns the total number of movies classified as hits. */
    fun numberOfHits() = getHits().size

    /** Returns the total number of movies classified as flops. */
    fun numberOfFlops() = getFlops().size

    /** Calculates the combined production budget across all stored movies. */
    fun totalBudget() = movies.sumOf { it.budget }

    /** Calculates the combined box office revenue across all stored movies. */
    fun totalBoxOffice() = movies.sumOf { it.boxOffice }

    /**
     * Helper method to check if a title already exists in the collection, optionally ignoring a specific movie ID (useful during updates).
     */
    private fun titleExists(title: String, ignoreId: Int): Boolean {
        return movies.any { it.id != ignoreId && it.title.equals(title, ignoreCase = true) }
    }

    /**
     * Loads movies from persistent storage using the configured serializer
     * and recalibrates the ID counter based on the loaded data.
     */
    fun load() {
        val array = serializer.read(Array<Movie>::class.java)
        movies = array.toCollection(ArrayList())
        // Recalculate lastId so newly added movies don't collide with loaded IDs
        lastId = (movies.maxOfOrNull { it.id } ?: -1) + 1
    }

    /**
     * Stores the current collection of movies to persistent storage using the serializer.
     */
    fun store() {
        serializer.write(movies)
    }
}