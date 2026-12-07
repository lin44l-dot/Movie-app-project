package model

data class Movie(
    var id: Int = 0,
    var title: String = "",
    var budget: Double = 0.0,
    var boxOffice: Double = 0.0
)
{
    override fun toString(): String {
        return "$id: $title | Budget: $budget | Box office: $boxOffice"
    }
}