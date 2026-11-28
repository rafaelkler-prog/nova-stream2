package com.novastream.app.ui

import androidx.lifecycle.ViewModel
import com.novastream.app.data.tmdb.TmdbRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AppViewModel @Inject constructor(
    val tmdb: TmdbRepository
) : ViewModel()
