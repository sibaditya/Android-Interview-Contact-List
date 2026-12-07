package com.example.contactbook.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.contactbook.presentation.components.ContactList
import com.example.contactbook.ui.theme.ContactBookTheme

@Composable
fun ContactListRoute(
    onContactClick: (Int) -> Unit,
    viewModel: ContactListViewModel = viewModel(factory = ContactListViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ContactListScreen(
        state = state,
        onSearchChange = viewModel::onSearchChange,
        onNameChange = viewModel::onNameChange,
        onPhoneChange = viewModel::onPhoneChange,
        onAdd = viewModel::onAdd,
        onRefresh = viewModel::onRefresh,
        onErrorShown = viewModel::onErrorShown,
        onContactClick = onContactClick
    )
}

@Composable
fun ContactListScreen(
    state: ContactListUiState,
    onSearchChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onAdd: () -> Unit,
    onRefresh: () -> Unit,
    onErrorShown: () -> Unit,
    onContactClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            onErrorShown()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Search contacts") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                }
            )

            if (state.isLoading) LinearProgressIndicator(Modifier.fillMaxWidth())

            ContactForm(
                name = state.name,
                phone = state.phone,
                isEditing = false,
                canSave = state.canSave,
                onNameChange = onNameChange,
                onPhoneChange = onPhoneChange,
                onSave = onAdd,
                onCancel = {}
            )

            TextButton(onClick = onRefresh, enabled = !state.isLoading) {
                Text("Refresh from server")
            }

            if (state.visibleContacts.isEmpty() && !state.isLoading) {
                Text(if (state.activeQuery.isNotEmpty()) "No matching contacts" else "No contacts yet")
            } else {
                ContactList(
                    contacts = state.visibleContacts,
                    onClick = { onContactClick(it.id) }
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactListScreenPreview() {
    ContactBookTheme {
        ContactListScreen(
            state = ContactListUiState(
                contacts = listOf(
                    Contact(1, "Ada Lovelace", "555-0100"),
                    Contact(2, "Alan Turing", "555-0101")
                )
            ),
            onSearchChange = {},
            onNameChange = {},
            onPhoneChange = {},
            onAdd = {},
            onRefresh = {},
            onErrorShown = {},
            onContactClick = {}
        )
    }
}
