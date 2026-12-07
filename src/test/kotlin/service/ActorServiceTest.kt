package service

import model.Actor
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import persistence.XMLSerializer
import java.io.File

class ActorServiceTest {

    private lateinit var maya: Actor
    private lateinit var daniel: Actor
    private lateinit var priya: Actor
    private lateinit var emptyActorService: ActorService
    private lateinit var populatedActorService: ActorService

    @BeforeEach
    fun setUp() {
        maya = Actor(0, "Maya Collins")
        daniel = Actor(0, "Daniel Reyes")
        priya = Actor(0, "Priya Nair")

        emptyActorService = ActorService(XMLSerializer(File("actors.xml")))
        populatedActorService = ActorService(XMLSerializer(File("empty-actors.xml")))
        populatedActorService.addActor(maya)
        populatedActorService.addActor(daniel)
    }

    @Nested
    inner class AddAndFind {

        @Test
        fun `add actor assigns incrementing ids`() {
            assertEquals(0, maya.id)
            assertEquals(1, daniel.id)
        }

        @Test
        fun `add actor increases size`() {
            assertEquals(0, emptyActorService.numberOfActors())
            emptyActorService.addActor(priya)
            assertEquals(1, emptyActorService.numberOfActors())
        }

        @Test
        fun `find actor by id returns null when missing`() {
            assertNull(populatedActorService.findActorById(99))
            assertNull(emptyActorService.findActorById(0))
        }

        @Test
        fun `find actor by id returns the right actor`() {
            assertEquals("Daniel Reyes", populatedActorService.findActorById(1)?.name)
        }
    }

    @Nested
    inner class UpdateAndDelete {

        @Test
        fun `update actor changes the name and keeps the id`() {
            assertTrue(populatedActorService.updateActor(0, Actor(0, "Maya C")))
            assertEquals("Maya C", populatedActorService.findActorById(0)?.name)
            assertEquals(0, populatedActorService.findActorById(0)?.id)
        }

        @Test
        fun `update actor returns false when missing`() {
            assertFalse(populatedActorService.updateActor(99, Actor(0, "Nobody")))
        }

        @Test
        fun `delete actor removes them`() {
            assertTrue(populatedActorService.deleteActor(0))
            assertEquals(1, populatedActorService.numberOfActors())
            assertNull(populatedActorService.findActorById(0))
        }

        @Test
        fun `delete actor returns false when missing`() {
            assertFalse(populatedActorService.deleteActor(99))
            assertFalse(emptyActorService.deleteActor(0))
        }
    }

    @Nested
    inner class Search {

        @Test
        fun `search by name ignores case and matches part of a name`() {
            val results = populatedActorService.searchActorsByName("rEy")
            assertEquals(1, results.size)
            assertEquals("Daniel Reyes", results[0].name)
        }

        @Test
        fun `search returns empty list when nothing matches`() {
            assertTrue(populatedActorService.searchActorsByName("zzz").isEmpty())
            assertTrue(emptyActorService.searchActorsByName("a").isEmpty())
        }
    }
}
