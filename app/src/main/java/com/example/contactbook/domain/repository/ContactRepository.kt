package com.example.contactbook.domain.repository

import com.example.contactbook.domain.model.Contact
import kotlinx.coroutines.flow.Flow

interface ContactRepository {
    val contacts: Flow<List<Contact>>
    suspend fun refresh(): Result<Unit>
    suspend fun add(name: String, phone: String): Result<Unit>
    suspend fun update(contact: Contact): Result<Unit>
    suspend fun delete(id: Int): Result<Unit>
}
