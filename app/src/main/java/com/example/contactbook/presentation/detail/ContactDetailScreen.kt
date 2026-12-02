package com.example.contactbook.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.contactbook.domain.model.Contact
import com.example.contactbook.presentation.components.ContactForm
import com.example.contactbook.ui.theme.ContactBookTheme

@Composable
fun ContactDetailRoute(
    onBack: () -> Unit,
    viewModel: ContactDetailViewModel = viewModel(factory = ContactDetailViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ContactDetailScreen(
        state = state,
        onBack = onBack,
        onEditClick = viewModel::onEditClick,
        onNameChange = viewModel::onNameChange,
        onPhoneChange = viewModel::onPhoneChange,
        onSave = viewModel::onSave,
        onCancelEdit = viewModel::onCancelEdit,
        onDelete = viewModel::onDelete,
        onErrorShown = viewModel::onErrorShown
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailScreen(
    state: ContactDetailUiState,
    onBack: () -> Unit,
    onEditClick: () -> Unit,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancelEdit: () -> Unit,
    onDelete: () -> Unit,
    onErrorShown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            onErrorShown()
        }
    }
    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) onBack()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Contact") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (state.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())

            val contact = state.contact
            when {
                contact == null -> {
                    if (!state.isDeleted) Text("Contact not found")
                }
                state.isEditing -> ContactForm(
                    name = state.name,
                    phone = state.phone,
                    isEditing = true,
                    canSave = state.canSave,
                    onNameChange = onNameChange,
                    onPhoneChange = onPhoneChange,
                    onSave = onSave,
                    onCancel = onCancelEdit
                )
                else -> {
                    Text(contact.name, style = MaterialTheme.typography.headlineMedium)
                    Text("Phone: ${contact.phone}")
                    Text("ID: ${contact.id}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onEditClick) { Text("Edit") }
                        OutlinedButton(onClick = onDelete, enabled = !state.isLoading) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactDetailScreenPreview() {
    ContactBookTheme {
        ContactDetailScreen(
            state = ContactDetailUiState(contact = Contact(1, "Ada Lovelace", "555-0100")),
            onBack = {},
            onEditClick = {},
            onNameChange = {},
            onPhoneChange = {},
            onSave = {},
            onCancelEdit = {},
            onDelete = {},
            onErrorShown = {}
        )
    }
}
