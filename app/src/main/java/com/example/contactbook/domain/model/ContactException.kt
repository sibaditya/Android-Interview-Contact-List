package com.example.contactbook.domain.model

sealed class ContactException(message: String) : Exception(message) {
    class Network : ContactException("No internet connection")
    class Server(val code: Int) : ContactException("Server error ($code)")
    class Validation(message: String) : ContactException(message)
    class Unknown(message: String?) : ContactException(message ?: "Something went wrong")
}
