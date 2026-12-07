package service

import model.CastMember
import persistence.Serializer

class CastService(serializerType: Serializer) {

    private var serializer: Serializer = serializerType
    private var cast = ArrayList<CastMember>()

    // Returns false if this actor is already in this movie's cast
    fun addToCast(member: CastMember): Boolean {
        if (findCastMember(member.movieId, member.actorId) != null) {
            return false
        }
        cast.add(member)
        return true
    }

    fun findCastMember(movieId: Int, actorId: Int): CastMember? {
        return cast.find { it.movieId == movieId && it.actorId == actorId }
    }

    fun getCastForMovie(movieId: Int): List<CastMember> {
        return cast.filter { it.movieId == movieId }
    }

    fun getCastForActor(actorId: Int): List<CastMember> {
        return cast.filter { it.actorId == actorId }
    }

    fun updateCastMember(movieId: Int, actorId: Int, salary: Double, role: String): Boolean {
        val member = findCastMember(movieId, actorId)
        if (member != null) {
            member.salary = salary
            member.role = role
            return true
        }
        return false
    }

    fun removeFromCast(movieId: Int, actorId: Int): Boolean {
        return cast.removeIf { it.movieId == movieId && it.actorId == actorId }
    }

    fun removeByMovie(movieId: Int) {
        cast.removeIf { it.movieId == movieId }
    }

    fun removeByActor(actorId: Int) {
        cast.removeIf { it.actorId == actorId }
    }

    fun numberOfCastMembers() = cast.size

    fun totalSalaryForActor(actorId: Int) = cast
        .filter { it.actorId == actorId }
        .sumOf { it.salary }

    fun load() {
        val array = serializer.read(Array<CastMember>::class.java)
        cast = array.toCollection(ArrayList())
    }

    fun store() {
        serializer.write(cast)
    }
}