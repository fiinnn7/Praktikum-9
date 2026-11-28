package com.example.pertemuan4

object Routes {
    const val HOME = "home"
    const val PROFILE = "profile"
    const val ABOUT = "about"
    const val DETAIL = "detail/{studentId}"
    const val FAVORITES = "favorites"

    fun detail(studentId: Int): String = "detail/$studentId"
}
