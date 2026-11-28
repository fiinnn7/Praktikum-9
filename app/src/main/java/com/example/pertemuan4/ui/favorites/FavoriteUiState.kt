package com.example.pertemuan4.ui.favorites

import com.example.pertemuan4.data.model.Student

data class FavoriteUiState (
    val students: List<Student> = emptyList(),
    val isLoading: Boolean = false,
    val errorMsg: String? = null,
    val isEmpty : Boolean = false,
    val sortOrder: String = "ASC",
)