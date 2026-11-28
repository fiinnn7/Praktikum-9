package com.example.pertemuan4.ui.detail

import com.example.pertemuan4.data.model.Student

data class DetailUiState(
    val student: Student? = null,
    val isLoading: Boolean = false,
    val errorMsg: String? = null,
    val isFavorite: Boolean = false
)
