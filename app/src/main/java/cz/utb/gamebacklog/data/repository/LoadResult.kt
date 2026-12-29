package cz.utb.gamebacklog.data.repository

import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

/** Reasons why loading from the internet can fail. */
enum class LoadError {
    NO_CONNECTION,
    INVALID_API_KEY,
    SERVER
}

/** Result of loading: either data, or the reason of the failure. */
sealed interface LoadResult<out T> {
    data class Success<T>(val data: T) : LoadResult<T>
    data class Failure(val error: LoadError) : LoadResult<Nothing>
}

/**
 * Runs a network request and turns its exceptions into [LoadResult.Failure].
 * ViewModels then do not depend on Retrofit exceptions.
 */
suspend fun <T> loadFromNetwork(request: suspend () -> T): LoadResult<T> {
    return try {
        LoadResult.Success(request())
    } catch (e: IOException) {
        // No internet, timeout or an interrupted connection.
        LoadResult.Failure(LoadError.NO_CONNECTION)
    } catch (e: HttpException) {
        // The server answered with an error code. 401 = missing or wrong API key.
        val error = if (e.code() == 401) LoadError.INVALID_API_KEY else LoadError.SERVER
        LoadResult.Failure(error)
    } catch (e: SerializationException) {
        // The response is not in the expected format.
        LoadResult.Failure(LoadError.SERVER)
    }
}
