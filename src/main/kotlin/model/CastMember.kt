package model

/**
 * Links one actor to one movie, with the pay and role they have in it.
 * Together these entries form the many-to-many relationship between movies and actors.
 *
 * @property movieId The id of the [Movie] the actor appears in.
 * @property actorId The id of the [Actor] who appears in the movie.
 * @property salary The actor's pay for this movie, in millions.
 * @property role The character the actor plays in this movie.
 */
data class CastMember(
    var movieId: Int = 0,
    var actorId: Int = 0,
    var salary: Double = 0.0,
    var role: String = ""
)