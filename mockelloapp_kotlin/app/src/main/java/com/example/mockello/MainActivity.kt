package com.example.mockello

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.mockello.navigation.MockelloApp
import com.example.mockello.ui.screens.LandingPage
import com.example.mockello.ui.theme.MockelloTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MockelloTheme {
                MockelloApp()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LandingPagePreview() {
    MockelloTheme {
        LandingPage()
    }
}