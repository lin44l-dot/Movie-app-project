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

//-----------------------------------------------------------------------
//   Services
//   One service per kind of data, each saving to its own XML file
//-----------------------------------------------------------------------

val movieService = MovieService(XMLSerializer(File("movies.xml")))
val actorService = ActorService(XMLSerializer(File("actors.xml")))
val castService = CastService(XMLSerializer(File("cast.xml")))

private val logger = KotlinLogging.logger {}

//-----------------------------------------------------------------------
//   Start up and main menu loop
//-----------------------------------------------------------------------

/** Entry point. Loads saved data (or sample data on first run), then shows the menu. */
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

/** Keeps showing the menu and running the chosen option until the user enters 0. */
fun runMenu() {
    var input: Int
    do {
        input = mainMenu()
        when (input) {
            // Movie menu
            1 -> addMovie()
            2 -> listMovies()
            3 -> updateMovie()
            4 -> deleteMovie()
            5 -> searchMovies()
            6 -> checkMovie()
            // Actor menu
            10 -> addActor()
            11 -> listActors()
            12 -> updateActor()
            13 -> deleteActor()
            14 -> searchActors()
            // Cast menu
            20 -> addActorToMovie()
            21 -> viewCastForMovie()
            22 -> viewMoviesForActor()
            23 -> updateCastEntry()
            24 -> removeActorFromMovie()
            // Reports menu
            30 -> movieReport()
            31 -> payReport()
            32 -> actorEarningsReport()
            // Save, load and exit
            90 -> save()
            91 -> load()
            0 -> logger.info { "Movie App Exiting" }
            else -> println("Invalid Option")
        }
    } while (input != 0)
}

/** Prints the main menu and returns the option number the user enters. */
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
//   Small helpers that give instant feedback (hit/flop, pay verdict)
//-----------------------------------------------------------------------

/** Returns "-> HIT" if the movie earned at least twice its budget, otherwise "-> FLOP". */
fun movieVerdictNote(movie: Movie): String {
    return if (isHit(movie.budget, movie.boxOffice)) "-> HIT" else "-> FLOP"
}

/** Returns the pay verdict (underpaid, fair or overpaid) for a cast member's salary against the movie's budget. */
fun payNote(member: CastMember, movie: Movie): String {
    return "-> ${payVerdict(member.salary, movie.budget)}"
}

//-----------------------------------------------------------------------
//   Movies
//   Add, list, update, delete, search and hit/flop check
//-----------------------------------------------------------------------

/** Asks the user for a movie's title, budget and box office and returns them as a [Movie] with the given id. */
private fun readMovieDetails(id: Int): Movie {
    val title = readNonBlankLine("Title: ")
    val budget = readValidPositiveDouble("Budget (millions): ")
    val boxOffice = readValidNonNegativeDouble("Box office (millions): ")
    return Movie(id, title, budget, boxOffice)
}

/** Reads a new movie from the user and adds it, unless the title is already taken. */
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
/** Checks whether a movie is a hit or a flop, and offers to save it if it is not already known. */
fun checkMovie() {
    val title = readNonBlankLine("Movie title: ")
    val known = movieService.findMovieByTitle(title)
    // Known movie: show the verdict straight away
    if (known != null) {
        println("${known.title} | Box office: ${known.boxOffice}")
        println(movieVerdictNote(known))
        return
    }

    // Unknown movie: ask for the numbers needed to judge it
    println("\"$title\" is not in our data.")
    println("To judge it we need its budget and box office, so please enter them.")
    val budget = readValidPositiveDouble("Budget (millions): ")
    val boxOffice = readValidNonNegativeDouble("Box office (millions): ")
    val movie = Movie(0, title.trim(), budget, boxOffice)
    println(movieVerdictNote(movie))

    // Optionally remember it for next time
    val save = readNextLine("Add it to our data so we know it next time? (y/n): ")
    if (save.trim().equals("y", ignoreCase = true)) {
        movieService.addMovie(movie)
        println("Movie added")
    }
}

/** Lists all movies, only the hits, or only the flops, depending on the user's choice. */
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

/** Replaces the details of an existing movie, found by its id. */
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

/** Deletes a movie by id, along with its cast entries. */
fun deleteMovie() {
    val id = readNextInt("Enter movie ID: ")
    if (movieService.deleteMovie(id)) {
        castService.removeByMovie(id)   // remove its cast entries too
        println("Deleted")
    } else {
        println("Not found")
    }
}

/** Searches movies by part of the title, ignoring case. */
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
//   Add, list, update, delete and search
//-----------------------------------------------------------------------

/** Reads a name from the user and adds a new actor. */
fun addActor() {
    val name = readNonBlankLine("Name: ")
    actorService.addActor(Actor(0, name))
    println("Actor added")
}

/** Prints every actor, or a message if there are none. */
fun listActors() {
    if (actorService.numberOfActors() == 0) {
        println("No actors stored")
    } else {
        actorService.getActors().forEach { println(it) }
    }
}

/** Changes the name of an existing actor, found by id. */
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

/** Deletes an actor by id, along with their cast entries. */
fun deleteActor() {
    val id = readNextInt("Enter actor ID: ")
    if (actorService.deleteActor(id)) {
        castService.removeByActor(id)   // remove their cast entries too
        println("Deleted")
    } else {
        println("Not found")
    }
}

/** Searches actors by part of their name, ignoring case. */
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
//   Each cast entry links one actor to one movie with a salary and role
//-----------------------------------------------------------------------

/** Adds an existing actor to an existing movie's cast with a salary and role. */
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

/** Shows a movie and everyone in its cast, with each salary and pay verdict. */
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

/** Shows an actor and every movie they are in, with each salary and pay verdict. */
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

/** Changes the salary and role of an actor already in a movie's cast. */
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

/** Removes an actor from a movie's cast without deleting the actor or the movie. */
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
//   Summaries built from the movie, actor and cast data
//-----------------------------------------------------------------------

/** Prints the number of movies, hits and flops, and the total box office. */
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

/** Counts underpaid, fair and overpaid cast members, listing each one who is not paid fairly. */
fun payReport() {
    var underpaid = 0
    var fair = 0
    var overpaid = 0

    // Go through every cast entry of every movie and tally its verdict
    movieService.getMovies().forEach { movie ->
        castService.getCastForMovie(movie.id).forEach { member ->
            val actorName = actorService.findActorById(member.actorId)?.name ?: "Unknown actor"
            val verdict = payVerdict(member.salary, movie.budget)
            when (verdict) {
                PayVerdict.UNDERPAID -> underpaid++
                PayVerdict.FAIR -> fair++
                PayVerdict.OVERPAID -> overpaid++
            }
            // Only print the ones that are not fair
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

/** Lists each actor's total salary across all movies, highest earner first. */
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
//   Save and load all three data sets to and from their XML files
//-----------------------------------------------------------------------

/** Writes movies, actors and cast to their XML files. */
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

/** Reads movies, actors and cast back from their XML files, replacing what is in memory. */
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