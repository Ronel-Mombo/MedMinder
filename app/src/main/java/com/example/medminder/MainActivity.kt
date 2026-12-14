package com.example.medminder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.medminder.navigation.MedMinderApp
import com.example.medminder.ui.theme.MedMinderTheme

/** The app's single activity. All screens are Compose functions shown inside it. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MedMinderTheme {
                MedMinderApp()
            }
        }
    }
}
