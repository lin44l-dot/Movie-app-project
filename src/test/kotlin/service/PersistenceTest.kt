package service

import model.Actor
import model.CastMember
import model.Movie
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import persistence.JSONSerializer
import persistence.XMLSerializer
import java.io.File
import java.io.FileNotFoundException

class PersistenceTest {

    // NOTE: Great practice! Using @TempDir prevents physical disk clutter and avoids test interference.
    @TempDir
    lateinit var dir: File

    @Test
    fun `movies survive a save and load using XML`() {
        val saved = MovieService(XMLSerializer(File(dir, "movies.xml")))
        saved.addMovie(Movie(0, "Stormfall", 150.0, 620.0))
        saved.addMovie(Movie(0, "Iron Tide", 200.0, 180.0))
        saved.store()

        val loaded = MovieService(XMLSerializer(File(dir, "movies.xml")))
        loaded.load()

        assertEquals(2, loaded.numberOfMovies())
        assertEquals(saved.getMovies(), loaded.getMovies())
    }

    @Test
    fun `movies survive a save and load using JSON`() {
        val saved = MovieService(JSONSerializer(File(dir, "movies.json")))
        saved.addMovie(Movie(0, "Stormfall", 150.0, 620.0))
        saved.store()

        val loaded = MovieService(JSONSerializer(File(dir, "movies.json")))
        loaded.load()

        assertEquals(saved.getMovies(), loaded.getMovies())
    }

    @Test
    fun `actors and cast survive a save and load`() {
        val actors = ActorService(XMLSerializer(File(dir, "actors.xml")))
        actors.addActor(Actor(0, "Maya Collins"))
        actors.store()
        val cast = CastService(XMLSerializer(File(dir, "cast.xml")))
        cast.addToCast(CastMember(0, 0, 25.0, "Captain Rhea"))
        cast.store()

        val loadedActors = ActorService(XMLSerializer(File(dir, "actors.xml")))
        loadedActors.load()
        val loadedCast = CastService(XMLSerializer(File(dir, "cast.xml")))
        loadedCast.load()

        assertEquals("Maya Collins", loadedActors.findActorById(0)?.name)
        assertEquals("Captain Rhea", loadedCast.findCastMember(0, 0)?.role)
    }

    @Test
    fun `ids carry on after a load so they stay unique`() {
        val saved = MovieService(XMLSerializer(File(dir, "movies.xml")))
        saved.addMovie(Movie(0, "One", 1.0, 1.0))
        saved.addMovie(Movie(0, "Two", 1.0, 1.0))
        saved.store()

        val loaded = MovieService(XMLSerializer(File(dir, "movies.xml")))
        loaded.load()
        val three = Movie(0, "Three", 1.0, 1.0)
        loaded.addMovie(three)

        // Verifies that loading recalculates lastId correctly so IDs do not reset to 0
        assertEquals(2, three.id)
    }

    @Test
    fun `loading a file that does not exist throws a clear error`() {
        val service = MovieService(XMLSerializer(File(dir, "missing.xml")))
        // Verifies graceful failure and exception handling when expected files are absent
        assertThrows(FileNotFoundException::class.java) { service.load() }
    }
}