package com.example.duochat.util

fun validateOnBlank(
    vararg strings: String
): Boolean {
    for (str in strings) {
        if (str.isBlank()) return false
    }
    return true
}

fun validateOnEmail(
    email: String
): Boolean {
    val regex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    return regex.matches(email)
}

fun validateOnPassword(
    password: String
): Boolean {
    if (password.length !in 8..24) {
        return false
    }

    val hasLetter = password.any {
        it.isLetter()
    }
    val hasDigit = password.any {
        it.isDigit()
    }

    return hasLetter && hasDigit
}