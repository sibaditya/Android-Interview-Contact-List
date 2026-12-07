package com.example.contactbook.presentation.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.contactbook.di.ServiceLocator
import com.example.contactbook.domain.usecase.GetContactsUseCase
import com.example.contactbook.domain.usecase.RefreshContactsUseCase
import com.example.contactbook.domain.usecase.SaveContactUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ContactListViewModel(
    getContacts: GetContactsUseCase,
    private val refreshContacts: RefreshContactsUseCase,
    private val saveContact: SaveContactUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactListUiState())
    val uiState: StateFlow<ContactListUiState> = _uiState.asStateFlow()

    private val queryInput = MutableStateFlow("")

    @OptIn(FlowPreview::class)
    private fun observeSearch() {
        viewModelScope.launch {
            queryInput
                // Wait 300ms after typing stops once 3+ chars are entered; reset immediately otherwise.
                .debounce { if (it.trim().length >= MIN_SEARCH_CHARS) SEARCH_DEBOUNCE_MS else 0L }
                .map { it.trim().takeIf { q -> q.length >= MIN_SEARCH_CHARS } ?: "" }
                .distinctUntilChanged()
                .collect { q -> _uiState.update { it.copy(activeQuery = q) } }
        }
    }

    init {
        observeSearch()
        viewModelScope.launch {
            getContacts().collect { list -> _uiState.update { it.copy(contacts = list) } }
        }
        onRefresh()
    }

    fun onRefresh() = launchWithLoading { refreshContacts() }
    fun onSearchChange(value: String) {
        _uiState.update { it.copy(searchQuery = value) }
        queryInput.value = value
    }

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }
    fun onPhoneChange(value: String) = _uiState.update { it.copy(phone = value) }

    fun onAdd() {
        val s = _uiState.value
        launchWithLoading {
            saveContact(id = null, name = s.name, phone = s.phone).onSuccess {
                _uiState.update { it.copy(name = "", phone = "") }
            }
        }
    }

    fun onErrorShown() = _uiState.update { it.copy(errorMessage = null) }

    private fun launchWithLoading(block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = block()
            _uiState.update {
                it.copy(isLoading = false, errorMessage = result.exceptionOrNull()?.message)
            }
        }
    }

    companion object {
        private const val MIN_SEARCH_CHARS = 3
        private const val SEARCH_DEBOUNCE_MS = 300L

        val Factory = viewModelFactory {
            initializer {
                val repo = ServiceLocator.contactRepository
                ContactListViewModel(
                    GetContactsUseCase(repo),
                    RefreshContactsUseCase(repo),
                    SaveContactUseCase(repo)
                )
            }
        }
    }
}
