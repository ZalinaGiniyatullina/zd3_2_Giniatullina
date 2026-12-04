package com.example.zd3_2_giniyatullina

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object OmdbApi {

    private const val API_KEY = "f4918bac"
    private const val BASE_URL = "https://www.omdbapi.com/"

    fun isConfigured(): Boolean {
        return API_KEY.isNotBlank()
    }

    //Ищет фильм по точному названию
    fun getByTitle(title: String): Movie? {
        if (!isConfigured()) return null

        val url = "$BASE_URL?apikey=$API_KEY&t=${encode(title)}&type=movie&plot=short"
        val json = request(url) ?: return null
        if (json.optString("Response") != "True") return null

        return parseMovie(json)
    }

    //Загружает подробную информацию о фильме по его IMDb ID
    fun getMovie(imdbID: String): Movie? {
        if (!isConfigured()) return null

        val url = "$BASE_URL?apikey=$API_KEY&i=${encode(imdbID)}&plot=full"
        val json = request(url) ?: return null
        if (json.optString("Response") != "True") return null

        return parseMovie(json)
    }

    private fun parseMovie(json: JSONObject): Movie {
        return Movie(
            imdbID = json.optString("imdbID"),
            title = json.optString("Title"),
            year = json.optString("Year"),
            poster = json.optString("Poster"),
            genre = json.optString("Genre"),
            plot = json.optString("Plot"),
            director = json.optString("Director"),
            actors = json.optString("Actors"),
            rating = json.optString("imdbRating")
        )
    }

    private fun request(urlString: String): JSONObject? {
        var connection: HttpURLConnection? = null

        try {
            val url = URL(urlString)
            connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.requestMethod = "GET"
            connection.setRequestProperty("Accept", "application/json")

            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: return null

            return JSONObject(text)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        } finally {
            connection?.disconnect()
        }
    }

    private fun encode(value: String): String {
        return URLEncoder.encode(value, "UTF-8")
    }
}
