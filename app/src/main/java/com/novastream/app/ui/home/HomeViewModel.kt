package com.novastream.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novastream.app.BuildConfig
import com.novastream.app.data.tmdb.TmdbMovie
import com.novastream.app.data.tmdb.TmdbRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeRow(val title: String, val items: List<TmdbMovie>)

sealed interface HomeState {
    data object Loading : HomeState
    data object MissingToken : HomeState
    data class Error(val message: String) : HomeState
    data class Ready(val hero: List<TmdbMovie>, val rows: List<HomeRow>) : HomeState
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: TmdbRepository
) : ViewModel() {

    private val _state = MutableStateFlow<HomeState>(HomeState.Loading)
    val state: StateFlow<HomeState> = _state.asStateFlow()

    init { load() }

    fun load() {
        if (BuildConfig.TMDB_READ_ACCESS_TOKEN.isBlank()) {
            _state.value = HomeState.MissingToken
            return
        }
        _state.value = HomeState.Loading
        viewModelScope.launch {
            val sources: List<Pair<String, suspend () -> Result<List<TmdbMovie>>>> = listOf(
                "Trending now" to { repository.trending() },
                "Popular TV shows" to { repository.popularTv() },
                "Now playing" to { repository.nowPlaying() },
                "Top rated" to { repository.topRated() },
                "Popular movies" to { repository.popularMovies() },
                "Action" to { repository.byGenre(28) },
                "Science fiction" to { repository.byGenre(878) },
                "Comedy" to { repository.byGenre(35) }
            )
            val results = coroutineScope {
                sources.map { (title, fetch) -> async { title to fetch() } }.awaitAll()
            }
            val rows = results.mapNotNull { (title, result) ->
                result.getOrNull()?.takeIf { it.isNotEmpty() }?.let { HomeRow(title, it) }
            }
            _state.value = if (rows.isEmpty()) {
                val reason = results.firstNotNullOfOrNull { it.second.exceptionOrNull()?.message }
                HomeState.Error(reason ?: "No content was returned.")
            } else {
                val hero = rows.first().items.filter { it.backdropUrl != null }.take(5)
                HomeState.Ready(hero, rows)
            }
        }
    }
}
