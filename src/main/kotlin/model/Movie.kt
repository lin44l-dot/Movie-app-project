package model

import utils.isHit

/**
 * Represents a movie in the movie tracker.
 *
 * @property id Unique id, set by [service.MovieService] when the movie is added.
 * @property title The movie's title. Titles must be unique, ignoring case.
 * @property budget The cost of making the movie, in millions.
 * @property boxOffice How much the movie earned, in millions.
 */
data class Movie(
    var id: Int = 0,
    var title: String = "",
    var budget: Double = 0.0,
    var boxOffice: Double = 0.0
) {
    /**
     * Returns the movie as "id: title | Box office: x | HIT" (or FLOP).
     * The budget is left out on purpose so it isn't revealed when movies are listed.
     */
    override fun toString(): String {
        val verdict = if (isHit(budget, boxOffice)) "HIT" else "FLOP"
        return "$id: $title | Box office: $boxOffice | $verdict"
    }
}