package com.example.contactbook.domain.usecase

import com.example.contactbook.domain.model.Contact
import com.example.contactbook.domain.repository.ContactRepository
import kotlinx.coroutines.flow.Flow

class GetContactsUseCase(private val repository: ContactRepository) {
    operator fun invoke(): Flow<List<Contact>> = repository.contacts
}
