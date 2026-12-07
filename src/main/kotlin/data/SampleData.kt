package data

import model.Actor
import model.CastMember
import model.Movie
import service.ActorService
import service.CastService
import service.MovieService

object SampleData {

    fun load(movieService: MovieService, actorService: ActorService, castService: CastService) {

        val stormfall = Movie(0, "Stormfall", 150.0, 620.0)         // hit
        val lastHarbor = Movie(0, "The Last Harbor", 60.0, 45.0)    // flop
        val neonNights = Movie(0, "Neon Nights", 40.0, 130.0)       // hit
        val paperKings = Movie(0, "Paper Kings", 100.0, 120.0)      // flop (under 2x)
        val quietRoad = Movie(0, "The Quiet Road", 15.0, 70.0)      // hit
        val ironTide = Movie(0, "Iron Tide", 200.0, 180.0)          // flop

        val maya = Actor(0, "Maya Collins")
        val daniel = Actor(0, "Daniel Reyes")
        val priya = Actor(0, "Priya Nair")
        val tom = Actor(0, "Tom Hargreaves")
        val elena = Actor(0, "Elena Voss")
        val jonah = Actor(0, "Jonah Pike")

        // addMovie / addActor set the id on each object
        listOf(stormfall, lastHarbor, neonNights, paperKings, quietRoad, ironTide)
            .forEach { movieService.addMovie(it) }
        listOf(maya, daniel, priya, tom, elena, jonah)
            .forEach { actorService.addActor(it) }

        // movieId, actorId, salary, role
        castService.addToCast(CastMember(stormfall.id, maya.id, 25.0, "Captain Rhea"))      // overpaid
        castService.addToCast(CastMember(stormfall.id, daniel.id, 8.0, "Lieutenant Cole"))  // fair
        castService.addToCast(CastMember(stormfall.id, priya.id, 2.0, "Dr. Anand"))         // underpaid

        castService.addToCast(CastMember(lastHarbor.id, tom.id, 12.0, "Harbor Master"))     // overpaid
        castService.addToCast(CastMember(lastHarbor.id, elena.id, 3.0, "Mara"))             // fair

        castService.addToCast(CastMember(neonNights.id, elena.id, 0.5, "DJ Lux"))           // underpaid
        castService.addToCast(CastMember(neonNights.id, jonah.id, 4.0, "Vince"))            // fair
        castService.addToCast(CastMember(neonNights.id, maya.id, 7.0, "Club Owner"))        // overpaid

        castService.addToCast(CastMember(paperKings.id, daniel.id, 10.0, "King Aldo"))      // fair
        castService.addToCast(CastMember(paperKings.id, tom.id, 18.0, "Marcus"))            // overpaid

        castService.addToCast(CastMember(quietRoad.id, priya.id, 1.0, "Asha"))              // fair
        castService.addToCast(CastMember(quietRoad.id, jonah.id, 0.2, "Hitchhiker"))        // underpaid

        castService.addToCast(CastMember(ironTide.id, maya.id, 30.0, "Admiral Voss"))       // fair (15%)
        castService.addToCast(CastMember(ironTide.id, daniel.id, 20.0, "Engineer Pike"))    // fair
        castService.addToCast(CastMember(ironTide.id, tom.id, 2.0, "Deckhand"))             // underpaid

    }
}