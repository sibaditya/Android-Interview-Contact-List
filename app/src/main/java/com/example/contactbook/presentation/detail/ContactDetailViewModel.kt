package com.example.contactbook.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.contactbook.di.ServiceLocator
import com.example.contactbook.domain.usecase.DeleteContactUseCase
import com.example.contactbook.domain.usecase.GetContactUseCase
import com.example.contactbook.domain.usecase.SaveContactUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ContactDetailViewModel(
    savedStateHandle: SavedStateHandle,
    getContact: GetContactUseCase,
    private val saveContact: SaveContactUseCase,
    private val deleteContact: DeleteContactUseCase
) : ViewModel() {

    private val contactId: Int = checkNotNull(savedStateHandle["contactId"])

    private val _uiState = MutableStateFlow(ContactDetailUiState())
    val uiState: StateFlow<ContactDetailUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            getContact(contactId).collect { c -> _uiState.update { it.copy(contact = c) } }
        }
    }

    fun onEditClick() = _uiState.update { s ->
        s.contact?.let { s.copy(isEditing = true, name = it.name, phone = it.phone) } ?: s
    }
    fun onCancelEdit() = _uiState.update { it.copy(isEditing = false) }
    fun onNameChange(value: String) = _uiState.update { it.copy(name = value) }
    fun onPhoneChange(value: String) = _uiState.update { it.copy(phone = value) }

    fun onSave() {
        val s = _uiState.value
        launchWithLoading {
            saveContact(contactId, s.name, s.phone).onSuccess {
                _uiState.update { it.copy(isEditing = false) }
            }
        }
    }

    fun onDelete() = launchWithLoading {
        deleteContact(contactId).onSuccess {
            _uiState.update { it.copy(isDeleted = true) }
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
                ContactDetailViewModel(
                    createSavedStateHandle(),
                    GetContactUseCase(repo),
                    SaveContactUseCase(repo),
                    DeleteContactUseCase(repo)
                )
            }
        }
    }
}
