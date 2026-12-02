package com.example.contactbook.presentation.list

import com.example.contactbook.domain.model.Contact

data class ContactListUiState(
    val contacts: List<Contact> = emptyList(),
    val name: String = "",
    val phone: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val canSave: Boolean get() = name.isNotBlank() && !isLoading
}
