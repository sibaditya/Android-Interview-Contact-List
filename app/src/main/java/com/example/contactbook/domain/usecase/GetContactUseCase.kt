package com.example.contactbook.domain.usecase

import com.example.contactbook.domain.model.Contact
import com.example.contactbook.domain.repository.ContactRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GetContactUseCase(private val repository: ContactRepository) {
    operator fun invoke(id: Int): Flow<Contact?> =
        repository.contacts.map { list -> list.find { it.id == id } }
}
