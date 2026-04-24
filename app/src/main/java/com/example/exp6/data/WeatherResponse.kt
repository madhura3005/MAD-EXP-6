package com.example.exp6.data

data class WeatherResponse(
    val main: Main,
    val weather: List<WeatherDescription>,
    val wind: Wind,
    val name: String
)

data class Main(
    val temp: Double,
    val feels_like: Double,
    val humidity: Int
)

data class Wind(
    val speed: Double
)

data class WeatherDescription(
    val main: String,
    val description: String,
    val icon: String // e.g., "04n"
)