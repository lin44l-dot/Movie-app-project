package service

import model.CastMember
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import persistence.XMLSerializer
import java.io.File

class CastServiceTest {

    private lateinit var castService: CastService

    @BeforeEach
    fun setUp() {
        // ISSUE: Using a real XML file ("empty-cast.xml") causes disk I/O during tests.
        // Consider using JUnit 5 @TempDir or an in-memory/mock serializer for better isolation.
        castService = CastService(XMLSerializer(File("empty-cast.xml")))

        // Pre-populating test data with hardcoded foreign-key IDs (movieId and actorId)
        castService.addToCast(CastMember(0, 0, 25.0, "Captain"))
        castService.addToCast(CastMember(0, 1, 8.0, "Lieutenant"))
        castService.addToCast(CastMember(1, 0, 3.0, "Mara"))
    }

    @Test
    fun `adding the same actor to the same movie twice is rejected`() {
        // Verifies duplicate composite keys (same movie and actor) are prevented
        assertFalse(castService.addToCast(CastMember(0, 0, 1.0, "Duplicate")))
        assertEquals(3, castService.numberOfCastMembers())
    }

    @Test
    fun `the same actor can be in different movies`() {
        // Verifies many-to-many relationship capability (one actor across multiple movies)
        assertEquals(1, castService.getCastForMovie(1).size)
        assertEquals(2, castService.getCastForActor(0).size)
    }

    @Test
    fun `update cast member changes salary and role`() {
        // Verifies updating fields for an existing cast entry
        assertTrue(castService.updateCastMember(0, 1, 9.5, "Commander"))
        val member = castService.findCastMember(0, 1)
        assertEquals(9.5, member!!.salary)
        assertEquals("Commander", member.role)
    }

    @Test
    fun `update cast member returns false when not in the cast`() {
        // Verifies failure response when attempting to update a non-existent cast link
        assertFalse(castService.updateCastMember(5, 5, 1.0, "None"))
    }

    @Test
    fun `remove from cast works only when the entry exists`() {
        // Verifies successful deletion and idempotency (deleting twice fails)
        assertTrue(castService.removeFromCast(0, 0))
        assertFalse(castService.removeFromCast(0, 0))
        assertEquals(2, castService.numberOfCastMembers())
    }

    @Test
    fun `removing by movie or actor clears all their entries`() {
        // Verifies cascade-like removal helpers for cleanup when movies or actors are deleted
        castService.removeByMovie(0)
        assertEquals(1, castService.numberOfCastMembers())
        castService.removeByActor(0)
        assertEquals(0, castService.numberOfCastMembers())
    }

    @Test
    fun `total salary adds up an actor's pay across movies`() {
        // Verifies calculation of aggregate metrics across multiple relationships
        assertEquals(28.0, castService.totalSalaryForActor(0))
        assertEquals(8.0, castService.totalSalaryForActor(1))
    }

    @Test
    fun `total salary is zero for an actor with no roles`() {
        // Verifies safe fallback behavior for actors with no earnings/cast history
        assertEquals(0.0, castService.totalSalaryForActor(99))
    }
}