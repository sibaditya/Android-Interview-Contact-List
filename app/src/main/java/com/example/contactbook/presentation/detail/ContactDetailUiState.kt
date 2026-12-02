package com.example.contactbook.presentation.detail

import com.example.contactbook.domain.model.Contact

data class ContactDetailUiState(
    val contact: Contact? = null,
    val isEditing: Boolean = false,
    val name: String = "",
    val phone: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isDeleted: Boolean = false
) {
    val canSave: Boolean get() = name.isNotBlank() && !isLoading
}
