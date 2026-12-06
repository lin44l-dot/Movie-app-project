package service

import model.Movie

class MovieService {

    private val movies = ArrayList<Movie>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    /** Returns false if a movie with the same title already exists. */
    fun addMovie(movie: Movie): Boolean {
        if (titleExists(movie.title, ignoreId = -1)) return false
        movie.id = getId()
        movies.add(movie)
        return true
    }

    fun getMovies(): List<Movie> = movies

    fun findMovie(id: Int): Movie? = movies.firstOrNull { it.id == id }

    fun updateMovie(id: Int, updated: Movie): Boolean {
        val index = movies.indexOfFirst { it.id == id }
        if (index == -1 || titleExists(updated.title, ignoreId = id)) return false
        updated.id = id
        movies[index] = updated
        return true
    }

    fun deleteMovie(id: Int): Boolean = movies.removeIf { it.id == id }

    fun searchMovies(text: String): List<Movie> =
        movies.filter { it.title.contains(text.trim(), ignoreCase = true) }

    fun getMoviesByVerdict(hit: Boolean): List<Movie> =
        movies.filter { it.isHit == hit }

    private fun titleExists(title: String, ignoreId: Int): Boolean =
        movies.any { it.id != ignoreId && it.title.equals(title.trim(), ignoreCase = true) }
}