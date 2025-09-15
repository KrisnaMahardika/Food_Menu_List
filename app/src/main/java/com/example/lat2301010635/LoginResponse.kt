package com.example.lat2301010635

data class LoginResponse(
    val success: Boolean,
    val message: String,
    val user: UserData?
)

data class UserData(
    val id: String,
    val username: String,
    val role: String
)

