package com.example.data

enum class AuthProvider(val label: String) {
    GOOGLE("Google"),
    EMAIL("E-mail e Senha"),
    GUEST("Visitante")
}

data class UserAccount(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val authProvider: AuthProvider = AuthProvider.EMAIL,
    val isLoggedIn: Boolean = false,
    val loginDate: String = ""
)
