import data.SampleData
import io.github.oshai.kotlinlogging.KotlinLogging
import model.Actor
import model.CastMember
import model.Movie
import persistence.XMLSerializer
import service.ActorService
import service.CastService
import service.MovieService
import utils.PayVerdict
import utils.isHit

import utils.payVerdict
import utils.readNextInt
import utils.readNextLine
import utils.readNonBlankLine
import utils.readValidNonNegativeDouble
import utils.readValidPositiveDouble
import java.io.File

val movieService = MovieService(XMLSerializer(File("movies.xml")))
val actorService = ActorService(XMLSerializer(File("actors.xml")))
val castService = CastService(XMLSerializer(File("cast.xml")))

private val logger = KotlinLogging.logger {}

fun main() {
    logger.info { "Movie App Starting" }
    // First run: no saved files yet, so start with sample data
    if (File("movies.xml").exists() && File("actors.xml").exists() && File("cast.xml").exists()) {
        load()
    } else {
        SampleData.load(movieService, actorService, castService)
        println("Sample data loaded")
    }
    runMenu()
}

fun runMenu() {
    var input: Int
    do {
        input = mainMenu()
        when (input) {
            1 -> addMovie()
            2 -> listMovies()
            3 -> updateMovie()
            4 -> deleteMovie()
            5 -> searchMovies()
            6 -> checkMovie()
            10 -> addActor()
            11 -> listActors()
            12 -> updateActor()
            13 -> deleteActor()
            14 -> searchActors()
            20 -> addActorToMovie()
            21 -> viewCastForMovie()
            22 -> viewMoviesForActor()
            23 -> updateCastEntry()
            24 -> removeActorFromMovie()
            30 -> movieReport()
            31 -> payReport()
            32 -> actorEarningsReport()
            90 -> save()
            91 -> load()
            0 -> logger.info { "Movie App Exiting" }
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

fun mainMenu(): Int {
    print(""" 
         > ----------------------------------
         > |       MOVIE TRACKER APP        |
         > ----------------------------------
         > | MOVIE MENU                     |
         > |   1) Add a movie               |
         > |   2) List movies               |
         > |   3) Update a movie            |
         > |   4) Delete a movie            |
         > |   5) Search movies by title    |
         > |   6) Hit or flop? (check one)  |
         > ----------------------------------
         > | ACTOR MENU                     |
         > |  10) Add an actor              |
         > |  11) List all actors           |
         > |  12) Update an actor           |
         > |  13) Delete an actor           |
         > |  14) Search actors by name     |
         > ----------------------------------
         > | CAST MENU                      |
         > |  20) Add actor to a movie      |
         > |  21) View cast of a movie      |
         > |  22) View movies of an actor   |
         > |  23) Update a cast entry       |
         > |  24) Remove actor from a movie |
         > ----------------------------------
         > | REPORTS MENU                   |
         > |  30) Movie report              |
         > |  31) Pay report                |
         > |  32) Actor earnings report     |
         > ----------------------------------
         > |  90) Save                      |
         > |  91) Load                      |
         > ----------------------------------
         > |   0) Exit                      |
         > ----------------------------------
         > """.trimMargin(">"))
    return readNextInt("==>> ")
}

//-----------------------------------------------------------------------
//   Messages shown straight after entering data
//-----------------------------------------------------------------------

fun movieVerdictNote(movie: Movie): String {
    return if (isHit(movie.budget, movie.boxOffice)) "-> HIT" else "-> FLOP"
}

fun payNote(member: CastMember, movie: Movie): String {
    return "-> ${payVerdict(member.salary, movie.budget)}"
}

//-----------------------------------------------------------------------
//   Movies
//-----------------------------------------------------------------------

private fun readMovieDetails(id: Int): Movie {
    val title = readNonBlankLine("Title: ")
    val budget = readValidPositiveDouble("Budget (millions): ")
    val boxOffice = readValidNonNegativeDouble("Box office (millions): ")
    return Movie(id, title, budget, boxOffice)
}

fun addMovie() {
    val movie = readMovieDetails(0)
    if (movieService.addMovie(movie)) {
        println("Movie added")
        println(movieVerdictNote(movie))
    } else {
        println("A movie with that title already exists")
    }
}

// Shows HIT or FLOP for a title without revealing the budget.
// If the movie is not in our data, the user has to supply the budget and box office.
fun checkMovie() {
    val title = readNonBlankLine("Movie title: ")
    val known = movieService.findMovieByTitle(title)
    if (known != null) {
        println("${known.title} | Box office: ${known.boxOffice}")
        println(movieVerdictNote(known))
        return
    }

    println("\"$title\" is not in our data.")
    println("To judge it we need its budget and box office, so please enter them.")
    val budget = readValidPositiveDouble("Budget (millions): ")
    val boxOffice = readValidNonNegativeDouble("Box office (millions): ")
    val movie = Movie(0, title.trim(), budget, boxOffice)
    println(movieVerdictNote(movie))

    val save = readNextLine("Add it to our data so we know it next time? (y/n): ")
    if (save.trim().equals("y", ignoreCase = true)) {
        movieService.addMovie(movie)
        println("Movie added")
    }
}

fun listMovies() {
    if (movieService.numberOfMovies() > 0) {
        val option = readNextInt(
            """
                  > --------------------------------
                  > |   1) View ALL movies         |
                  > |   2) View HITS               |
                  > |   3) View FLOPS              |
                  > --------------------------------
         > ==>> """.trimMargin(">")
        )

        when (option) {
            1 -> movieService.getMovies().forEach { println(it) }
            2 -> movieService.getHits().forEach { println(it) }
            3 -> movieService.getFlops().forEach { println(it) }
            else -> println("Invalid option entered: $option")
        }
    } else {
        println("Option Invalid - No movies stored")
    }
}

fun updateMovie() {
    val id = readNextInt("Enter movie ID: ")
    if (movieService.findMovieById(id) == null) {
        println("Not found")
        return
    }
    val updated = readMovieDetails(id)
    if (movieService.updateMovie(id, updated)) {
        println("Updated")
        println(movieVerdictNote(updated))
    } else {
        println("That title is already used by another movie")
    }
}

fun deleteMovie() {
    val id = readNextInt("Enter movie ID: ")
    if (movieService.deleteMovie(id)) {
        castService.removeByMovie(id)   // remove its cast entries too
        println("Deleted")
    } else {
        println("Not found")
    }
}

fun searchMovies() {
    val content = readNextLine("Enter title to search for: ")
    if (content.isBlank()) {
        println("Nothing entered to search for")
    } else {
        val results = movieService.searchMoviesByTitle(content)
        if (results.isEmpty()) println("No matches") else results.forEach { println(it) }
    }
}

//-----------------------------------------------------------------------
//   Actors
//-----------------------------------------------------------------------

fun addActor() {
    val name = readNonBlankLine("Name: ")
    actorService.addActor(Actor(0, name))
    println("Actor added")
}

fun listActors() {
    if (actorService.numberOfActors() == 0) {
        println("No actors stored")
    } else {
        actorService.getActors().forEach { println(it) }
    }
}

fun updateActor() {
    val id = readNextInt("Enter actor ID: ")
    if (actorService.findActorById(id) == null) {
        println("Not found")
        return
    }
    val name = readNonBlankLine("Name: ")
    actorService.updateActor(id, Actor(id, name))
    println("Updated")
}

fun deleteActor() {
    val id = readNextInt("Enter actor ID: ")
    if (actorService.deleteActor(id)) {
        castService.removeByActor(id)   // remove their cast entries too
        println("Deleted")
    } else {
        println("Not found")
    }
}

fun searchActors() {
    val content = readNextLine("Enter name to search for: ")
    if (content.isBlank()) {
        println("Nothing entered to search for")
    } else {
        val results = actorService.searchActorsByName(content)
        if (results.isEmpty()) println("No matches") else results.forEach { println(it) }
    }
}

//-----------------------------------------------------------------------
//   Cast (many-to-many between movies and actors)
//-----------------------------------------------------------------------

fun addActorToMovie() {
    val movieId = readNextInt("Enter movie ID: ")
    val movie = movieService.findMovieById(movieId)
    if (movie == null) {
        println("Movie not found")
        return
    }
    val actorId = readNextInt("Enter actor ID: ")
    val actor = actorService.findActorById(actorId)
    if (actor == null) {
        println("Actor not found")
        return
    }
    val salary = readValidNonNegativeDouble("Salary (millions): ")
    val role = readNonBlankLine("Role: ")

    val member = CastMember(movieId, actorId, salary, role)
    if (castService.addToCast(member)) {
        println("Added ${actor.name} to ${movie.title}")
        println(payNote(member, movie))
    } else {
        println("Actor is already in this movie's cast")
    }
}

fun viewCastForMovie() {
    val movieId = readNextInt("Enter movie ID: ")
    val movie = movieService.findMovieById(movieId)
    if (movie == null) {
        println("Movie not found")
        return
    }
    println(movie)
    if (castService.getCastForMovie(movieId).isEmpty()) {
        println("  No cast added yet")
    }
    castService.getCastForMovie(movieId).forEach { member ->
        val actor = actorService.findActorById(member.actorId)
        if (actor != null) {
            println("  ${actor.name} as ${member.role} | Salary: ${member.salary} | " +
                    "${payVerdict(member.salary, movie.budget)}")
        }
    }
}

fun viewMoviesForActor() {
    val actorId = readNextInt("Enter actor ID: ")
    val actor = actorService.findActorById(actorId)
    if (actor == null) {
        println("Actor not found")
        return
    }
    println(actor)
    if (castService.getCastForActor(actorId).isEmpty()) {
        println("  Not in any movie yet")
    }
    castService.getCastForActor(actorId).forEach { member ->
        val movie = movieService.findMovieById(member.movieId)
        if (movie != null) {
            println("  ${movie.title} as ${member.role} | Salary: ${member.salary} | " +
                    "${payVerdict(member.salary, movie.budget)}")
        }
    }
}

fun updateCastEntry() {
    val movieId = readNextInt("Enter movie ID: ")
    val actorId = readNextInt("Enter actor ID: ")
    val movie = movieService.findMovieById(movieId)
    if (movie == null || castService.findCastMember(movieId, actorId) == null) {
        println("That actor is not in this movie's cast")
        return
    }
    val salary = readValidNonNegativeDouble("Salary (millions): ")
    val role = readNonBlankLine("Role: ")

    castService.updateCastMember(movieId, actorId, salary, role)
    println("Updated")
    println(payNote(CastMember(movieId, actorId, salary, role), movie))
}

fun removeActorFromMovie() {
    val movieId = readNextInt("Enter movie ID: ")
    val actorId = readNextInt("Enter actor ID: ")
    if (castService.removeFromCast(movieId, actorId)) {
        println("Removed")
    } else {
        println("That actor is not in this movie's cast")
    }
}

//-----------------------------------------------------------------------
//   Reports
//-----------------------------------------------------------------------

fun movieReport() {
    println("""
        | ----------------------
        | MOVIE REPORT
        | ----------------------
        | Total Movies:     ${movieService.numberOfMovies()}
        | Hits:             ${movieService.numberOfHits()}
        | Flops:            ${movieService.numberOfFlops()}
        | Total Box Office: ${movieService.totalBoxOffice()}
        | ----------------------
    """.trimIndent())
}

fun payReport() {
    var underpaid = 0
    var fair = 0
    var overpaid = 0

    movieService.getMovies().forEach { movie ->
        castService.getCastForMovie(movie.id).forEach { member ->
            val actorName = actorService.findActorById(member.actorId)?.name ?: "Unknown actor"
            val verdict = payVerdict(member.salary, movie.budget)
            when (verdict) {
                PayVerdict.UNDERPAID -> underpaid++
                PayVerdict.FAIR -> fair++
                PayVerdict.OVERPAID -> overpaid++
            }
            if (verdict != PayVerdict.FAIR) {
                println("$actorName in ${movie.title}: $verdict")
            }
        }
    }

    println("""
        | ----------------------
        | PAY REPORT
        | ----------------------
        | Underpaid: $underpaid
        | Fair:      $fair
        | Overpaid:  $overpaid
        | ----------------------
    """.trimIndent())
}

fun actorEarningsReport() {
    if (actorService.numberOfActors() == 0) {
        println("No actors stored")
        return
    }
    println("ACTOR EARNINGS (millions)")
    actorService.getActors()
        .sortedByDescending { castService.totalSalaryForActor(it.id) }
        .forEach { println("  ${it.name}: ${castService.totalSalaryForActor(it.id)}") }
}

//-----------------------------------------------------------------------
//   Persistence
//-----------------------------------------------------------------------

fun save() {
    try {
        movieService.store()
        actorService.store()
        castService.store()
        println("Saved")
    } catch (e: Exception) {
        System.err.println("Error writing to file: $e")
    }
}

fun load() {
    try {
        castService.load()
        actorService.load()
        movieService.load()
        println("Loaded")
    } catch (e: Exception) {
        System.err.println("Error reading from file: $e")
    }
}
