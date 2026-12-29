package cz.utb.gamebacklog.data.remote

import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

private const val BASE_URL = "https://api.rawg.io/api/"

val rawgJson = Json {
    // The response has many fields the app does not use.
    ignoreUnknownKeys = true
    // RAWG sometimes sends null instead of a value or a list. Use the default value then.
    coerceInputValues = true
}

fun createRawgApi(apiKey: String): RawgApi {
    val client = OkHttpClient.Builder()
        .addInterceptor(apiKeyInterceptor(apiKey))
        .build()

    return Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(rawgJson.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(RawgApi::class.java)
}

/** Adds the parameter ?key=... to every request, so the endpoints do not have to. */
private fun apiKeyInterceptor(apiKey: String) = Interceptor { chain ->
    val request = chain.request()
    val urlWithKey = request.url.newBuilder()
        .addQueryParameter("key", apiKey)
        .build()
    chain.proceed(request.newBuilder().url(urlWithKey).build())
}
