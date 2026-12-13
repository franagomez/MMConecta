package cl.grupo11.mmconecta.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Cliente Retrofit para la API pública externa TheMealDB (recetas), que es la
 * API externa que pide la pauta (IE3.1.3). Es un cliente aparte del de
 * ApiClient.kt porque apunta a otro servidor (themealdb.com, no nuestro
 * backend), así que no interfiere con los datos locales ni con los
 * microservicios propios.
 */
object MealApiClient {

    private const val BASE_URL = "https://www.themealdb.com/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val api: MealApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MealApiService::class.java)
    }
}
