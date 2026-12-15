package com.example.praktikum10_jasonmanuel_245150201111050

object Routes {
    const val HOME = "home"
    const val PROFILE = "profile"
    const val ABOUT = "about"
    const val FAVORITES = "favorites"
    const val LOCATION = "location"
    const val DETAIL = "detail/{studentId}"
    
    fun detail(studentId: Int): String {
        return "detail/$studentId"
    }
}
