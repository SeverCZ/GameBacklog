package cz.utb.gamebacklog.ui.components

import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val czechDateFormat = DateTimeFormatter.ofPattern("d. M. yyyy")

/** Converts a date from RAWG to the Czech format: "2013-09-17" -> "17. 9. 2013". */
fun formatReleaseDate(released: String): String =
    LocalDate.parse(released).format(czechDateFormat)
