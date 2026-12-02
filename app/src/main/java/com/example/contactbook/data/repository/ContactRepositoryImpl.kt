package com.example.contactbook.data.repository

import com.example.contactbook.data.mapper.toDomain
import com.example.contactbook.data.mapper.toDto
import com.example.contactbook.data.remote.ContactApi
import com.example.contactbook.data.remote.ContactDto
import com.example.contactbook.domain.model.Contact
import com.example.contactbook.domain.model.ContactException
import com.example.contactbook.domain.repository.ContactRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import retrofit2.HttpException
import java.io.IOException

class ContactRepositoryImpl(private val api: ContactApi) : ContactRepository {

    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    override val contacts: Flow<List<Contact>> = _contacts.asStateFlow()

    override suspend fun refresh() = safeCall {
        _contacts.value = api.getContacts().map { it.toDomain() }
    }

    override suspend fun add(name: String, phone: String) = safeCall {
        api.createContact(ContactDto(name = name, phone = phone))
        // The fake API always returns id 11, so we generate our own id.
        val newId = (_contacts.value.maxOfOrNull { it.id } ?: 0) + 1
        _contacts.update { it + Contact(newId, name, phone) }
    }

    override suspend fun update(contact: Contact) = safeCall {
        api.updateContact(contact.id, contact.toDto())
        _contacts.update { list -> list.map { if (it.id == contact.id) contact else it } }
    }

    override suspend fun delete(id: Int) = safeCall {
        api.deleteContact(id)
        _contacts.update { list -> list.filterNot { it.id == id } }
    }

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Result.failure(ContactException.Network())
    } catch (e: HttpException) {
        Result.failure(ContactException.Server(e.code()))
    } catch (e: Exception) {
        Result.failure(ContactException.Unknown(e.message))
    }
}
