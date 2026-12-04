package com.example.zd3_2_giniyatullina

import java.io.Serializable

//Один фильм. Поля заполняются из ответа OMDb API

data class Movie(
    val imdbID: String,
    val title: String,
    val year: String,
    val poster: String,
    val genre: String = "",
    val plot: String = "",
    val director: String = "",
    val actors: String = "",
    val rating: String = ""
) : Serializable
