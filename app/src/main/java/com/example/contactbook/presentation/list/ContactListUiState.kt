package com.example.contactbook.presentation.list

import com.example.contactbook.domain.model.Contact

data class ContactListUiState(
    val contacts: List<Contact> = emptyList(),
    val searchQuery: String = "",
    val activeQuery: String = "",
    val name: String = "",
    val phone: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val visibleContacts: List<Contact>
        get() = if (activeQuery.isBlank()) contacts
        else contacts.filter {
            it.name.contains(activeQuery, ignoreCase = true) ||
                it.phone.contains(activeQuery, ignoreCase = true)
        }

    val canSave: Boolean get() = name.isNotBlank() && !isLoading
}
