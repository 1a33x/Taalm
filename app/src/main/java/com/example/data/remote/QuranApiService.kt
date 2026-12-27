package com.example.data.remote

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SurahListResponse(
    val code: Int,
    val status: String,
    val data: List<SurahDto>
)

@JsonClass(generateAdapter = true)
data class SurahDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val numberOfAyahs: Int,
    val revelationType: String
)

@JsonClass(generateAdapter = true)
data class MultiEditionSurahResponse(
    val code: Int,
    val status: String,
    val data: List<EditionSurahDto>
)

@JsonClass(generateAdapter = true)
data class EditionSurahDto(
    val number: Int,
    val name: String,
    val englishName: String,
    val englishNameTranslation: String,
    val revelationType: String,
    val numberOfAyahs: Int,
    val ayahs: List<AyahDto>,
    val edition: EditionInfoDto
)

@JsonClass(generateAdapter = true)
data class AyahDto(
    val number: Int,
    val text: String,
    val numberInSurah: Int
)

@JsonClass(generateAdapter = true)
data class EditionInfoDto(
    val identifier: String,
    val language: String,
    val name: String
)

interface QuranApiService {
    @GET("v1/surah")
    suspend fun getAllSurahs(): SurahListResponse

    @GET("v1/surah/{number}/editions/quran-uthmani,ar.muyassar,en.sahih")
    suspend fun getSurahWithTafsirAndTranslation(
        @Path("number") surahNumber: Int
    ): MultiEditionSurahResponse

    companion object {
        const val BASE_URL = "https://api.alquran.cloud/"

        fun audioUrl(reciterId: String, globalAyahNumber: Int): String {
            val bitrate = when (reciterId) {
                "ar.husary", "ar.minshawi" -> "128"
                "ar.abdulbasitmurattal" -> "192"
                else -> "128"
            }
            return "https://cdn.islamic.network/quran/audio/$bitrate/$reciterId/$globalAyahNumber.mp3"
        }

        fun createClient(): OkHttpClient {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            return OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(25, TimeUnit.SECONDS)
                .addInterceptor(logging)
                .build()
        }

        fun create(client: OkHttpClient = createClient()): QuranApiService {
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(QuranApiService::class.java)
        }
    }
}
