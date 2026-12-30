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
        @Query("search") search: String?
    ): GameListDto

    @GET("games/{id}")
    suspend fun getGameDetail(@Path("id") id: Int): GameDetailDto
}
