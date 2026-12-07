package model

/**
 * Represents an actor in the movie tracker.
 *
 * @property id Unique id, set by [service.ActorService] when the actor is added.
 * @property name The actor's full name.
 */
data class Actor(
    var id: Int = 0,
    var name: String = ""
) {
    /** Returns the actor as "id: name", e.g. "0: Maya Collins". */
    override fun toString(): String {
        return "$id: $name"
    }
}