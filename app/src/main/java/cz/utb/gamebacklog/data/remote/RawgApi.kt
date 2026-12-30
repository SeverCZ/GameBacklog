package cz.utb.gamebacklog.data.remote

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/** RAWG endpoints. Retrofit generates the implementation of this interface. */
interface RawgApi {

    @GET("games")
    suspend fun getGames(
        @Query("page") page: Int,
        @Query("page_size") pageSize: Int,
        // Retrofit leaves out parameters that are null.
        @Query("search") search: String?,
        @Query("genres") genreId: Int?,
        @Query("parent_platforms") platformId: Int?
    ): GameListDto

    @GET("games/{id}")
    suspend fun getGameDetail(@Path("id") id: Int): GameDetailDto

    @GET("genres")
    suspend fun getGenres(): GenreListDto

    // Parent platforms are whole families, e.g. PlayStation instead of PS4 and PS5.
    @GET("platforms/lists/parents")
    suspend fun getPlatforms(): PlatformListDto
}
