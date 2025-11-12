package com.example.nganyaexpress

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.nganyaexpress.ui.navigation.NganyaExpressNavigation
import com.example.nganyaexpress.ui.theme.LocalThemeController
import com.example.nganyaexpress.ui.theme.NganyaExpressTheme
import com.example.nganyaexpress.ui.theme.ThemeController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDark by rememberSaveable { mutableStateOf(false) }
            CompositionLocalProvider(
                LocalThemeController provides ThemeController(
                    isDark = isDark,
                    setDark = { isDark = it }
                )
            ) {
                NganyaExpressTheme(darkTheme = isDark) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        NganyaExpressNavigation()
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NganyaExpressPreview() {
    NganyaExpressTheme { NganyaExpressNavigation() }
}