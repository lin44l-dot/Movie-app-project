package service

import model.CastMember
import persistence.Serializer

/**
 * Service class responsible for managing [CastMember] relationships (linking movies and actors),
 * handling relational queries (by movie or actor), updates, removals, and persistence coordination.
 *
 * @property serializerType The underlying persistence mechanism (e.g., JSON or XML serializer) used to store cast data.
 */
class CastService(serializerType: Serializer) {

    // The active serializer instance used for load and store operations
    private var serializer: Serializer = serializerType

    // In-memory list holding the collection of cast relationships
    private var cast = ArrayList<CastMember>()

    /**
     * Adds a cast member if they are not already associated with the movie.
     *
     * @param member The [CastMember] relationship to add.
     * @return `true` if the member was successfully added, or `false` if they are already in the movie's cast.
     */
    fun addToCast(member: CastMember): Boolean {
        // Prevent duplicate entries for the same actor in the same movie
        if (findCastMember(member.movieId, member.actorId) != null) {
            return false
        }
        cast.add(member)
        return true
    }

    /**
     * Finds and returns a specific cast relationship by movie ID and actor ID.
     *
     * @param movieId The ID of the movie.
     * @param actorId The ID of the actor.
     * @return The matching [CastMember], or `null` if the relationship doesn't exist.
     */
    fun findCastMember(movieId: Int, actorId: Int): CastMember? {
        return cast.find { it.movieId == movieId && it.actorId == actorId }
    }

    /**
     * Retrieves all cast members associated with a specific movie.
     *
     * @param movieId The ID of the movie.
     * @return A list of [CastMember] objects for the movie.
     */
    fun getCastForMovie(movieId: Int): List<CastMember> {
        return cast.filter { it.movieId == movieId }
    }

    /**
     * Retrieves all cast relationships/roles associated with a specific actor.
     *
     * @param actorId The ID of the actor.
     * @return A list of [CastMember] objects for the actor.
     */
    fun getCastForActor(actorId: Int): List<CastMember> {
        return cast.filter { it.actorId == actorId }
    }

    /**
     * Updates the salary and role for a specific cast member relationship.
     *
     * @param movieId The ID of the movie.
     * @param actorId The ID of the actor.
     * @param salary The updated salary amount.
     * @param role The updated role description.
     * @return `true` if the cast member was found and updated, `false` otherwise.
     */
    fun updateCastMember(movieId: Int, actorId: Int, salary: Double, role: String): Boolean {
        val member = findCastMember(movieId, actorId)
        if (member != null) {
            member.salary = salary
            member.role = role
            return true
        }
        return false
    }

    /**
     * Removes a specific actor from a specific movie's cast.
     *
     * @param movieId The ID of the movie.
     * @param actorId The ID of the actor.
     * @return `true` if a record was removed, `false` otherwise.
     */
    fun removeFromCast(movieId: Int, actorId: Int): Boolean {
        return cast.removeIf { it.movieId == movieId && it.actorId == actorId }
    }

    /**
     * Removes all cast records associated with a specific movie (e.g., when a movie is deleted).
     *
     * @param movieId The ID of the movie being removed.
     */
    fun removeByMovie(movieId: Int) {
        cast.removeIf { it.movieId == movieId }
    }

    /**
     * Removes all cast records associated with a specific actor (e.g., when an actor is deleted).
     *
     * @param actorId The ID of the actor being removed.
     */
    fun removeByActor(actorId: Int) {
        cast.removeIf { it.actorId == actorId }
    }

    /**
     * Returns the total number of cast relationships stored.
     */
    fun numberOfCastMembers() = cast.size

    /**
     * Calculates the total combined salary earned by a specific actor across all their roles.
     *
     * @param actorId The ID of the actor.
     * @return The sum of all salaries for the actor.
     */
    fun totalSalaryForActor(actorId: Int) = cast
        .filter { it.actorId == actorId }
        .sumOf { it.salary }

    /**
     * Loads the collection of cast members from persistent storage using the configured serializer.
     */
    fun load() {
        val array = serializer.read(Array<CastMember>::class.java)
        cast = array.toCollection(ArrayList())
    }

    /**
     * Stores the current collection of cast members to persistent storage using the serializer.
     */
    fun store() {
        serializer.write(cast)
    }
}