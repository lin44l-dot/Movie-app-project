package model

data class Movie(
    var id: Int,
    val title: String,
    val budget: Double,
    val boxOffice: Double
) {
    init {
        require(title.isNotBlank()) { "Title cannot be empty" }
        require(budget > 0) { "Budget must be greater than 0" }
        require(boxOffice >= 0) { "Box office cannot be negative" }
    }

    /** A movie is a hit if it earned at least twice its budget. */
    val isHit: Boolean
        get() = boxOffice >= budget * HIT_MULTIPLIER

    override fun toString(): String {
        val verdict = if (isHit) "HIT" else "FLOP"
        return "$id: $title | Budget: $budget | Box office: $boxOffice [$verdict]"
    }

    companion object {
        const val HIT_MULTIPLIER = 2.0
    }
}