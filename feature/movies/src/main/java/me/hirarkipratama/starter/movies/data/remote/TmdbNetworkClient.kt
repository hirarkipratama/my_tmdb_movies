package me.hirarkipratama.starter.movies.data.remote

import android.content.Context
import com.chuckerteam.chucker.api.ChuckerInterceptor
import me.hirarkipratama.starter.movies.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class TmdbNetworkClient(private val context: Context) {
    fun <T> create(service: Class<T>): T {
        val authInterceptor = Interceptor { chain ->
            val request = chain.request()
            val builder = request.newBuilder()

            val token = BuildConfig.TMDB_READ_ACCESS_TOKEN.trim()
            val apiKey = BuildConfig.TMDB_API_KEY.trim()
            if (token.isNotEmpty()) {
                builder.header("Authorization", "Bearer $token")
            }

            var url = request.url()
            if (token.isEmpty() && apiKey.isNotEmpty()) {
                url = url.newBuilder().addQueryParameter("api_key", apiKey).build()
            }
            builder.url(url)
            chain.proceed(builder.build())
        }

        val clientBuilder = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)

        if (BuildConfig.DEBUG) {
            clientBuilder.addInterceptor(ChuckerInterceptor.Builder(context).build())
        }

        return Retrofit.Builder()
            .baseUrl(BuildConfig.TMDB_BASE_URL)
            .client(clientBuilder.build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(service)
    }
}
