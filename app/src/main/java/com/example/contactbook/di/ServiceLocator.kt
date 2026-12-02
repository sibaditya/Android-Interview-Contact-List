package com.example.contactbook.di

import com.example.contactbook.data.remote.NetworkModule
import com.example.contactbook.data.repository.ContactRepositoryImpl
import com.example.contactbook.domain.repository.ContactRepository

object ServiceLocator {
    val contactRepository: ContactRepository by lazy {
        ContactRepositoryImpl(NetworkModule.contactApi)
    }
}
