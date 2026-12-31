package cz.utb.gamebacklog.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class ReleaseDateTest {

    @Test
    fun date_isInCzechFormat() {
        assertEquals("17. 9. 2013", formatReleaseDate("2013-09-17"))
    }
}
