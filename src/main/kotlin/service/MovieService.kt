package service

import model.Movie
import persistence.Serializer
import utils.isHit

class MovieService(serializerType: Serializer) {

    private var serializer: Serializer = serializerType

    private var movies = ArrayList<Movie>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    // Returns false if a movie with this title already exists
    fun addMovie(movie: Movie): Boolean {
        if (titleExists(movie.title, -1)) {
            return false
        }
        movie.id = getId()
        movies.add(movie)
        return true
    }

    fun getMovies(): List<Movie> {
        return movies
    }

    fun findMovieById(id: Int): Movie? {
        return movies.find { it.id == id }
    }

    fun findMovieByTitle(title: String): Movie? {
        return movies.find { it.title.equals(title.trim(), ignoreCase = true) }
    }

    fun updateMovie(id: Int, updated: Movie): Boolean {
        val index = movies.indexOfFirst { it.id == id }
        if (index == -1 || titleExists(updated.title, id)) {
            return false
        }
        updated.id = id
        movies[index] = updated
        return true
    }

    fun deleteMovie(id: Int): Boolean {
        return movies.removeIf { it.id == id }
    }

    fun searchMoviesByTitle(content: String) = movies
        .filter { movie -> movie.title.contains(content, ignoreCase = true) }

    fun getHits() = movies.filter { movie -> isHit(movie.budget, movie.boxOffice) }

    fun getFlops() = movies.filter { movie -> !isHit(movie.budget, movie.boxOffice) }

    fun numberOfMovies() = movies.size
    fun numberOfHits() = getHits().size
    fun numberOfFlops() = getFlops().size
    fun totalBudget() = movies.sumOf { it.budget }
    fun totalBoxOffice() = movies.sumOf { it.boxOffice }

    private fun titleExists(title: String, ignoreId: Int): Boolean {
        return movies.any { it.id != ignoreId && it.title.equals(title, ignoreCase = true) }
    }

    fun load() {
        val array = serializer.read(Array<Movie>::class.java)
        movies = array.toCollection(ArrayList())
        lastId = (movies.maxOfOrNull { it.id } ?: -1) + 1
    }

    fun store() {
        serializer.write(movies)
    }
}