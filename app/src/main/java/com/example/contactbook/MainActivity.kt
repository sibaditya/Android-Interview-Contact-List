package com.example.contactbook

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.contactbook.presentation.navigation.AppNavGraph
import com.example.contactbook.ui.theme.ContactBookTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ContactBookTheme { AppNavGraph() }
        }
    }
}
