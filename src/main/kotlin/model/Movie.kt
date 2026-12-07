package model

import utils.isHit

data class Movie(
    var id: Int = 0,
    var title: String = "",
    var budget: Double = 0.0,
    var boxOffice: Double = 0.0
)
{
    override fun toString(): String {
        val verdict = if (isHit(budget, boxOffice)) "HIT" else "FLOP"
        return "$id: $title | Box office: $boxOffice | $verdict"
    }
}