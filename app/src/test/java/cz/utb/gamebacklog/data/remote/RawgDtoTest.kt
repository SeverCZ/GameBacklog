package cz.utb.gamebacklog.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class RawgDtoTest {

    @Test
    fun gameList_isParsed() {
        val json = """
            {
              "count": 1,
              "next": null,
              "results": [{
                "id": 3498,
                "slug": "grand-theft-auto-v",
                "name": "Grand Theft Auto V",
                "released": "2013-09-17",
                "background_image": "https://media.rawg.io/gta.jpg",
                "rating": 4.47,
                "genres": [{ "id": 4, "name": "Action", "slug": "action" }]
              }]
            }
        """

        val game = rawgJson.decodeFromString<GameListDto>(json).results.single()

        assertEquals(3498, game.id)
        assertEquals("Grand Theft Auto V", game.name)
        assertEquals("https://media.rawg.io/gta.jpg", game.imageUrl)
        assertEquals("Action", game.genres.single().name)
    }

    @Test
    fun gameDetail_withNullFields_usesDefaults() {
        val json = """
            {
              "id": 1,
              "name": "Unknown game",
              "description_raw": null,
              "released": null,
              "background_image": null,
              "parent_platforms": null
            }
        """

        val game = rawgJson.decodeFromString<GameDetailDto>(json)

        assertEquals("", game.description)
        assertNull(game.released)
        assertEquals(emptyList<PlatformWrapperDto>(), game.platforms)
    }
}
