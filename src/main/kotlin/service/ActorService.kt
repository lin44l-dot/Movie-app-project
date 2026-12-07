package service

import model.Actor
import persistence.Serializer

class ActorService(serializerType: Serializer) {

    private var serializer: Serializer = serializerType

    private var actors = ArrayList<Actor>()
    private var lastId = 0

    // Longhand version of getId()
    private fun getId(): Int {
        val currentId = lastId
        lastId = lastId + 1
        return currentId
    }

    fun addActor(actor: Actor) {
        actor.id = getId()
        actors.add(actor)
    }

    fun getActors(): List<Actor> {
        return actors
    }

    fun findActorById(id: Int): Actor? {
        return actors.find { it.id == id }
    }

    fun updateActor(id: Int, updated: Actor): Boolean {
        val index = actors.indexOfFirst { it.id == id }
        if (index != -1) {
            updated.id = id
            actors[index] = updated
            return true
        }
        return false
    }

    fun deleteActor(id: Int): Boolean {
        return actors.removeIf { it.id == id }
    }

    fun searchActorsByName(content: String) = actors
        .filter { actor -> actor.name.contains(content, ignoreCase = true) }

    fun numberOfActors() = actors.size

    fun load() {
        val array = serializer.read(Array<Actor>::class.java)
        actors = array.toCollection(ArrayList())
        lastId = (actors.maxOfOrNull { it.id } ?: -1) + 1
    }

    fun store() {
        serializer.write(actors)
    }
}