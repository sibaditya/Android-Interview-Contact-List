package com.example.contactbook.domain.usecase

import com.example.contactbook.domain.model.Contact
import com.example.contactbook.domain.model.ContactException
import com.example.contactbook.domain.repository.ContactRepository

class SaveContactUseCase(private val repository: ContactRepository) {
    suspend operator fun invoke(id: Int?, name: String, phone: String): Result<Unit> {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            return Result.failure(ContactException.Validation("Name is required"))
        }
        val cleanPhone = phone.trim()
        return if (id == null) repository.add(cleanName, cleanPhone)
        else repository.update(Contact(id, cleanName, cleanPhone))
    }
}
