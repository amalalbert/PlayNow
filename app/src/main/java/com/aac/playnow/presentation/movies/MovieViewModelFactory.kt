package com.aac.playnow.presentation.movies

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.aac.playnow.domain.repository.MovieRepository
import com.aac.playnow.domain.usecase.RefreshMoviesUseCase
import com.aac.playnow.domain.usecase.SearchMoviesUseCase

class MovieViewModelFactory(
    private val repository: MovieRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(MovieViewModel::class.java)) {
            return MovieViewModel(
                SavedStateHandle(),
                SearchMoviesUseCase(repository),
                RefreshMoviesUseCase(repository)
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}