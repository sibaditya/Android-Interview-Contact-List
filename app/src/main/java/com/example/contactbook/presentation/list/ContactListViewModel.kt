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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ContactListViewModel(
    getContacts: GetContactsUseCase,
    private val refreshContacts: RefreshContactsUseCase,
    private val saveContact: SaveContactUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactListUiState())
    val uiState: StateFlow<ContactListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getContacts().collect { list -> _uiState.update { it.copy(contacts = list) } }
        }
        onRefresh()
    }

    fun onRefresh() = launchWithLoading { refreshContacts() }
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
