package com.example.zd3_2_giniyatullina

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView

//Основной экран приложения

class MoviesActivity : AppCompatActivity() {

    // Каналы и фильмы, которые загружаются для каждого канала через OMDb API.
    private val channels = listOf(
        "Боевики" to listOf(
            "The Terminator",
            "Die Hard",
            "John Wick",
            "Mad Max: Fury Road",
            "Gladiator",
            "The Dark Knight"
        ),
        "Комедии" to listOf(
            "The Mask",
            "Home Alone",
            "Dumb and Dumber",
            "Bruce Almighty",
            "The Hangover",
            "Mrs. Doubtfire"
        ),
        "Фантастика" to listOf(
            "Interstellar",
            "Inception",
            "The Matrix",
            "Avatar",
            "Blade Runner 2049",
            "Dune"
        ),
        "Драмы" to listOf(
            "The Shawshank Redemption",
            "Forrest Gump",
            "Titanic",
            "The Godfather",
            "Fight Club",
            "The Green Mile"
        )
    )

    private lateinit var adapter: MovieAdapter
    private lateinit var searchInput: EditText
    private lateinit var progress: ProgressBar
    private lateinit var emptyText: TextView
    private lateinit var fragmentContainer: View

    private val allMovies = mutableListOf<Movie>()
    private val channelButtons = mutableListOf<Button>()
    private var loadGeneration = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movies)

        searchInput = findViewById(R.id.searchInput)
        progress = findViewById(R.id.progress)
        emptyText = findViewById(R.id.emptyText)

        val recycler = findViewById<RecyclerView>(R.id.moviesRecycler)

        recycler.layoutManager = GridLayoutManager(this, 3)

        adapter = MovieAdapter { movie ->
        }

        recycler.adapter = adapter

        buildChannelMenu()

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                applyFilter(s?.toString().orEmpty())
            }
        })

        selectChannel(0)

        //ставим фокус на первый канал
        channelButtons.firstOrNull()?.post {
            channelButtons.firstOrNull()?.requestFocus()
        }
    }

    //Создаёт кнопки каналов в горизонтальном меню
    private fun buildChannelMenu() {
        val menu = findViewById<LinearLayout>(R.id.channelMenu)

        channels.forEachIndexed { index, channel ->
            val button = Button(this)
            button.text = channel.first
            button.isAllCaps = false
            button.textSize = 18f
            button.setTextColor(Color.WHITE)
            button.background = ContextCompat.getDrawable(this, R.drawable.channel_button)
            button.stateListAnimator = null
            button.minWidth = 0
            button.minimumWidth = 0
            button.setPadding((24), (10), (24), (10))

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.marginEnd = (12)
            button.layoutParams = params

            button.setOnClickListener {
                selectChannel(index)
            }

            menu.addView(button)
            channelButtons.add(button)
        }
    }

    //Переключает канал и загружает фильмы выбранного жанра
    private fun selectChannel(index: Int) {
        channelButtons.forEachIndexed { buttonIndex, button ->
            button.isSelected = buttonIndex == index
            button.setTextColor(if (buttonIndex == index) Color.BLACK else Color.WHITE)
        }

        // При смене канала сбрасываем поиск, чтобы показать все фильмы канала
        if (searchInput.text.isNotEmpty()) {
            searchInput.setText("")
        }

        loadChannel(index)
    }

    //Загружает фильмы канала в фоне
    private fun loadChannel(index: Int) {
        if (!OmdbApi.isConfigured()) {
            allMovies.clear()
            adapter.setItems(emptyList())
            progress.visibility = View.GONE
            emptyText.text = "Вставьте API-ключ OMDb в файл OmdbApi.kt"
            emptyText.visibility = View.VISIBLE
            return
        }

        val generation = ++loadGeneration
        allMovies.clear()
        adapter.setItems(emptyList())
        progress.visibility = View.VISIBLE
        emptyText.visibility = View.GONE

        Thread {
            val loaded = mutableListOf<Movie>()

            for (title in channels[index].second) {
                val movie = OmdbApi.getByTitle(title)

                if (movie != null &&
                    movie.imdbID.isNotBlank() &&
                    loaded.none { it.imdbID == movie.imdbID }
                ) {
                    loaded.add(movie)

                    runOnUiThread {
                        if (generation == loadGeneration) {
                            allMovies.add(movie)
                            applyFilter(searchInput.text.toString())
                        }
                    }
                }
            }

            runOnUiThread {
                if (generation == loadGeneration) {
                    progress.visibility = View.GONE

                    if (loaded.isEmpty()) {
                        emptyText.text = getString(R.string.load_error)
                        emptyText.visibility = View.VISIBLE
                    } else {
                        applyFilter(searchInput.text.toString())
                    }
                }
            }
        }.start()
    }

    //Фильтрует уже загруженный список по названию фильма
    private fun applyFilter(query: String) {
        val filtered = if (query.isBlank()) {
            allMovies.toList()
        } else {
            allMovies.filter { it.title.contains(query, ignoreCase = true) }
        }

        adapter.setItems(filtered)

        if (filtered.isEmpty() && progress.visibility != View.VISIBLE) {
            emptyText.text = getString(R.string.nothing_found)
            emptyText.visibility = View.VISIBLE
        } else {
            emptyText.visibility = View.GONE
        }
    }

}
