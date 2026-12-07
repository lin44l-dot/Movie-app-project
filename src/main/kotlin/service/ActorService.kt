package service

import model.Actor
import persistence.Serializer

/**
 * Service class responsible for managing [Actor] entities, handling in-memory CRUD operations,
 * and coordinating with a [Serializer] for data persistence (saving and loading).
 *
 * @property serializerType The underlying persistence mechanism (e.g., JSON or XML serializer) used to store actors.
 */
class ActorService(serializerType: Serializer) {

    // The active serializer instance used for load and store operations
    private var serializer: Serializer = serializerType

    // In-memory list holding the collection of actors
    private var actors = ArrayList<Actor>()

    // Tracks the last generated ID to ensure unique identifiers for new actors
    private var lastId = 0

    /**
     * Generates and returns a new unique identifier, incrementing the counter.
     */
    private fun getId(): Int = lastId++

    /**
     * Adds a new actor to the collection, automatically assigning a unique ID.
     *
     * @param actor The [Actor] to add.
     */
    fun addActor(actor: Actor) {
        actor.id = getId()
        actors.add(actor)
    }

    /**
     * Returns a list of all currently stored actors.
     *
     * @return A [List] of [Actor] items.
     */
    fun getActors(): List<Actor> {
        return actors
    }

    /**
     * Finds and returns an actor by their unique identifier.
     *
     * @param id The unique identifier of the actor.
     * @return The found [Actor], or `null` if no match exists.
     */
    fun findActorById(id: Int): Actor? {
        return actors.find { it.id == id }
    }

    /**
     * Updates an existing actor identified by their ID with new data.
     *
     * @param id The ID of the actor to update.
     * @param updated An [Actor] object containing the updated information.
     * @return `true` if the actor was successfully found and updated, `false` otherwise.
     */
    fun updateActor(id: Int, updated: Actor): Boolean {
        val index = actors.indexOfFirst { it.id == id }
        if (index != -1) {
            updated.id = id // Preserve the original ID
            actors[index] = updated
            return true
        }
        return false
    }

    /**
     * Deletes an actor from the collection by their ID.
     *
     * @param id The ID of the actor to remove.
     * @return `true` if an actor was removed, `false` otherwise.
     */
    fun deleteActor(id: Int): Boolean {
        return actors.removeIf { it.id == id }
    }

    /**
     * Searches for actors whose names contain the specified query string (case-insensitive).
     *
     * @param content The search string to look for within actor names.
     * @return A list of matching [Actor] objects.
     */
    fun searchActorsByName(content: String) = actors
        .filter { actor -> actor.name.contains(content, ignoreCase = true) }

    /**
     * Returns the total number of actors currently stored.
     */
    fun numberOfActors() = actors.size

    /**
     * Loads actors from the persistent storage using the configured serializer
     * and recalibrates the ID counter based on the loaded data.
     */
    fun load() {
        val array = serializer.read(Array<Actor>::class.java)
        actors = array.toCollection(ArrayList())
        // Recalculate lastId so newly added actors don't collide with loaded IDs
        lastId = (actors.maxOfOrNull { it.id } ?: -1) + 1
    }

    /**
     * Stores the current collection of actors to persistent storage using the serializer.
     */
    fun store() {
        serializer.write(actors)
    }
}