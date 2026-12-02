package com.example.contactbook.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.contactbook.ui.theme.ContactBookTheme

@Composable
fun ContactForm(
    name: String,
    phone: String,
    isEditing: Boolean,
    canSave: Boolean,
    onNameChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = phone,
            onValueChange = onPhoneChange,
            label = { Text("Phone") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onSave, enabled = canSave) {
                Text(if (isEditing) "Update" else "Add")
            }
            if (isEditing) {
                OutlinedButton(onClick = onCancel) { Text("Cancel") }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ContactFormPreview() {
    ContactBookTheme {
        ContactForm(
            name = "Ada Lovelace",
            phone = "555-0100",
            isEditing = false,
            canSave = true,
            onNameChange = {},
            onPhoneChange = {},
            onSave = {},
            onCancel = {}
        )
    }
}
