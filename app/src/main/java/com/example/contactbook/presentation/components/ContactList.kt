package com.example.contactbook.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.contactbook.domain.model.Contact
import com.example.contactbook.ui.theme.ContactBookTheme

@Composable
fun ContactList(
    contacts: List<Contact>,
    onClick: (Contact) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier) {
        items(contacts, key = { it.id }) { contact ->
            Column(
                Modifier.fillMaxWidth().clickable { onClick(contact) }.padding(12.dp)
            ) {
                Text(contact.name, style = MaterialTheme.typography.titleMedium)
                Text(contact.phone, style = MaterialTheme.typography.bodyMedium)
            }
            HorizontalDivider()
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactListPreview() {
    ContactBookTheme {
        ContactList(
            contacts = listOf(
                Contact(1, "Ada Lovelace", "555-0100"),
                Contact(2, "Alan Turing", "555-0101")
            ),
            onClick = {}
        )
    }
}
