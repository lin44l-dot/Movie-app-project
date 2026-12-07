
import data.SampleData
import model.Actor
import model.CastMember
import model.Movie
import persistence.XMLSerializer
import service.ActorService
import service.CastService
import service.MovieService
import utils.PayVerdict
import utils.isHit
import utils.payShare
import utils.payVerdict
import utils.readNextInt
import utils.readNextLine
import utils.readNonBlankLine
import utils.readValidNonNegativeDouble
import utils.readValidPositiveDouble
import java.io.File

// Create the services for movies, actors and cast members
val movieService = MovieService(XMLSerializer(File("movies.xml")))
val actorService = ActorService(XMLSerializer(File("actors.xml")))
val castService = CastService(XMLSerializer(File("cast.xml")))

// Main function that starts the Movie App
// Loads saved data or sample data before displaying the menu
fun main() {
    println("Movie App Starting")

    if (File("movies.xml").exists() &&
        File("actors.xml").exists() &&
        File("cast.xml").exists()) {

        load()

    } else {
        SampleData.load(movieService, actorService, castService)
        println("Sample data loaded")
    }

    runMenu()
}

// Displays the menu and runs the selected option
// Repeats until the user chooses to exit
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

            0 -> println("Movie App Exiting")

            else -> println("Invalid Option")
        }

    } while (input != 0)
}

// Displays all the available options in the Movie App
// Returns the option selected by the user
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

// ---------------------------------------------------------
// Messages shown after entering data
// ---------------------------------------------------------

// Creates a message showing if a movie is a hit or a flop
fun movieVerdictNote(movie: Movie): String {
    val ratio = movie.boxOffice / movie.budget

    return if (isHit(movie.budget, movie.boxOffice)) {
        "-> HIT: earned ${"%.1f".format(ratio)}x its budget."
    } else {
        "-> FLOP: earned only ${"%.1f".format(ratio)}x its budget."
    }
}

// Creates a message showing how much of the movie budget
// was used to pay an actor
fun payNote(member: CastMember, movie: Movie): String {
    val percent = payShare(member.salary, movie.budget) * 100

    return "-> ${payVerdict(member.salary, movie.budget)}: paid ${"%.1f".format(percent)}% of the budget."
}

// ---------------------------------------------------------
// MOVIES
// Functions for adding, listing, updating, deleting
// and searching movies
// ---------------------------------------------------------

// Reads the details needed to create a movie
private fun readMovieDetails(id: Int): Movie {
    val title = readNonBlankLine("Title: ")
    val budget = readValidPositiveDouble("Budget (millions): ")
    val boxOffice = readValidNonNegativeDouble("Box office (millions): ")

    return Movie(id, title, budget, boxOffice)
}

// Adds a new movie to the Movie App
fun addMovie() {
    val movie = readMovieDetails(0)

    if (movieService.addMovie(movie)) {
        println("Movie added")
        println(movieVerdictNote(movie))
    } else {
        println("A movie with that title already exists")
    }
}

// Displays all movies, hits or flops
fun listMovies() {
    if (movieService.numberOfMovies() > 0) {

        val option = readNextInt(
            """
            > --------------------------------
            > |   1) View ALL movies         |
            > |   2) View HITS               |
            > |   3) View FLOPS              |
            > --------------------------------
            > ==>>
            """.trimMargin(">")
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

// Updates an existing movie using its ID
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

// Deletes a movie and removes its cast entries
fun deleteMovie() {
    val id = readNextInt("Enter movie ID: ")

    if (movieService.deleteMovie(id)) {
        castService.removeByMovie(id)
        println("Deleted")
    } else {
        println("Not found")
    }
}

// Searches for movies using part or all of their title
fun searchMovies() {
    val content = readNextLine("Enter title to search for: ")

    if (content.isBlank()) {
        println("Nothing entered to search for")
    } else {
        val results = movieService.searchMoviesByTitle(content)

        if (results.isEmpty()) {
            println("No matches")
        } else {
            results.forEach { println(it) }
        }
    }
}

// ---------------------------------------------------------
// ACTORS
// Functions for adding, listing, updating, deleting
// and searching actors
// ---------------------------------------------------------

// Adds a new actor
fun addActor() {
    val name = readNonBlankLine("Name: ")

    actorService.addActor(Actor(0, name))

    println("Actor added")
}

// Displays all actors stored in the Movie App
fun listActors() {
    if (actorService.numberOfActors() == 0) {
        println("No actors stored")
    } else {
        actorService.getActors().forEach { println(it) }
    }
}

// Updates an actor using their ID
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

// Deletes an actor and removes their cast entries
fun deleteActor() {
    val id = readNextInt("Enter actor ID: ")

    if (actorService.deleteActor(id)) {
        castService.removeByActor(id)
        println("Deleted")
    } else {
        println("Not found")
    }
}

// Searches for actors using part or all of their name
fun searchActors() {
    val content = readNextLine("Enter name to search for: ")

    if (content.isBlank()) {
        println("Nothing entered to search for")
    } else {
        val results = actorService.searchActorsByName(content)

        if (results.isEmpty()) {
            println("No matches")
        } else {
            results.forEach { println(it) }
        }
    }
}

// ---------------------------------------------------------
// CAST
// Functions for managing which actors appear in movies
// ---------------------------------------------------------

// Adds an actor to a movie with their salary and role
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

// Displays all actors in a selected movie
fun viewCastForMovie() {
    val movieId = readNextInt("Enter movie ID: ")
    val movie = movieService.findMovieById(movieId)

    if (movie == null) {
        println("Movie not found")
        return
    }

    println(movie)

    val castMembers = castService.getCastForMovie(movieId)

    if (castMembers.isEmpty()) {
        println("  No cast added yet")
    }

    castMembers.forEach { member ->
        val actor = actorService.findActorById(member.actorId)

        if (actor != null) {
            println(
                "  ${actor.name} as ${member.role} | Salary: ${member.salary} | " +
                        "${payVerdict(member.salary, movie.budget)}"
            )
        }
    }
}

// Displays all movies that a selected actor appears in
fun viewMoviesForActor() {
    val actorId = readNextInt("Enter actor ID: ")
    val actor = actorService.findActorById(actorId)

    if (actor == null) {
        println("Actor not found")
        return
    }

    println(actor)

    val castMembers = castService.getCastForActor(actorId)

    if (castMembers.isEmpty()) {
        println("  Not in any movie yet")
    }

    castMembers.forEach { member ->
        val movie = movieService.findMovieById(member.movieId)

        if (movie != null) {
            println(
                "  ${movie.title} as ${member.role} | Salary: ${member.salary} | " +
                        "${payVerdict(member.salary, movie.budget)}"
            )
        }
    }
}

// Updates an actor's role and salary in a movie
fun updateCastEntry() {
    val movieId = readNextInt("Enter movie ID: ")
    val actorId = readNextInt("Enter actor ID: ")

    val movie = movieService.findMovieById(movieId)

    if (movie == null ||
        castService.findCastMember(movieId, actorId) == null) {

        println("That actor is not in this movie's cast")
        return
    }

    val salary = readValidNonNegativeDouble("Salary (millions): ")
    val role = readNonBlankLine("Role: ")

    castService.updateCastMember(movieId, actorId, salary, role)

    println("Updated")
    println(payNote(CastMember(movieId, actorId, salary, role), movie))
}

// Removes an actor from a movie's cast
fun removeActorFromMovie() {
    val movieId = readNextInt("Enter movie ID: ")
    val actorId = readNextInt("Enter actor ID: ")

    if (castService.removeFromCast(movieId, actorId)) {
        println("Removed")
    } else {
        println("That actor is not in this movie's cast")
    }
}

// ---------------------------------------------------------
// REPORTS
// Functions for displaying information about movies
// and actors
// ---------------------------------------------------------

// Displays the number of movies, hits, flops and financial totals
fun movieReport() {
    println("""
        | ----------------------
        | MOVIE REPORT
        | ----------------------
        | Total Movies:     ${movieService.numberOfMovies()}
        | Hits:             ${movieService.numberOfHits()}
        | Flops:            ${movieService.numberOfFlops()}
        | Total Budget:     ${movieService.totalBudget()}
        | Total Box Office: ${movieService.totalBoxOffice()}
        | ----------------------
    """.trimIndent())
}

// Counts how many actors are underpaid, fairly paid or overpaid
fun payReport() {
    var underpaid = 0
    var fair = 0
    var overpaid = 0

    movieService.getMovies().forEach { movie ->

        castService.getCastForMovie(movie.id).forEach { member ->

            val actorName =
                actorService.findActorById(member.actorId)?.name ?: "Unknown actor"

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

// Displays actors ordered by their total earnings
fun actorEarningsReport() {
    if (actorService.numberOfActors() == 0) {
        println("No actors stored")
        return
    }

    println("ACTOR EARNINGS (millions)")

    actorService.getActors()
        .sortedByDescending {
            castService.totalSalaryForActor(it.id)
        }
        .forEach {
            println(
                "  ${it.name}: ${castService.totalSalaryForActor(it.id)}"
            )
        }
}

// ---------------------------------------------------------
// SAVE AND LOAD
// Functions for saving and loading Movie App data
// ---------------------------------------------------------

// Saves movies, actors and cast members to their XML files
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

// Loads movies, actors and cast members from their XML files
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
