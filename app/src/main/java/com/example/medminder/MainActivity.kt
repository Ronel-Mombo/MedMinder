package com.example.medminder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.medminder.data.FirestoreMedicationRepository
import com.example.medminder.navigation.MedMinderApp
import com.example.medminder.ui.AuthViewModel
import com.example.medminder.ui.MedViewModel
import com.example.medminder.ui.screens.SignInScreen
import com.example.medminder.ui.theme.MedMinderTheme

/**
 * The app's single activity. All screens are Compose functions shown inside it.
 * Signed out -> the sign-in screen. Signed in -> the main app, using that user's Firestore data.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MedMinderTheme {
                val authViewModel: AuthViewModel = viewModel()
                val user by authViewModel.user.collectAsState()
                val busy by authViewModel.busy.collectAsState()
                val error by authViewModel.error.collectAsState()

                val signedIn = user
                if (signedIn == null) {
                    SignInScreen(
                        busy = busy,
                        error = error,
                        onSignIn = authViewModel::signIn,
                        onRegister = authViewModel::register
                    )
                } else {
                    val uid = signedIn.uid
                    // key = uid gives each user their own ViewModel (and so their own data)
                    val medViewModel: MedViewModel = viewModel(
                        key = uid,
                        factory = viewModelFactory {
                            initializer { MedViewModel(FirestoreMedicationRepository(uid)) }
                        }
                    )
                    MedMinderApp(
                        viewModel = medViewModel,
                        userEmail = signedIn.email ?: "",
                        onSignOut = authViewModel::signOut
                    )
                }
            }
        }
    }
}
