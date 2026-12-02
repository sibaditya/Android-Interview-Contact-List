package com.example.contactbook.domain.usecase

import com.example.contactbook.domain.repository.ContactRepository

class DeleteContactUseCase(private val repository: ContactRepository) {
    suspend operator fun invoke(id: Int): Result<Unit> = repository.delete(id)
}
