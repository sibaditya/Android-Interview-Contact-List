package com.example.contactbook.domain.usecase

import com.example.contactbook.domain.repository.ContactRepository

class RefreshContactsUseCase(private val repository: ContactRepository) {
    suspend operator fun invoke(): Result<Unit> = repository.refresh()
}
