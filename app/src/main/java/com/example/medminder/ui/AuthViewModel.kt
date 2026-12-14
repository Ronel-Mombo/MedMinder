package com.example.medminder.ui

import androidx.lifecycle.ViewModel
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Wraps Firebase Authentication: who is signed in, and the sign-in / register / sign-out actions. */
class AuthViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val _user = MutableStateFlow(auth.currentUser)
    val user: StateFlow<FirebaseUser?> = _user

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy

    // Firebase tells us whenever the signed-in user changes (sign in, sign out)
    private val listener = FirebaseAuth.AuthStateListener { _user.value = it.currentUser }

    init {
        auth.addAuthStateListener(listener)
    }

    override fun onCleared() {
        auth.removeAuthStateListener(listener)
    }

    fun signIn(email: String, password: String) =
        track(auth.signInWithEmailAndPassword(email.trim(), password))

    fun register(email: String, password: String) =
        track(auth.createUserWithEmailAndPassword(email.trim(), password))

    fun signOut() = auth.signOut()

    // Shows a spinner while the request runs and keeps Firebase's error message if it fails
    private fun track(task: Task<AuthResult>) {
        _busy.value = true
        _error.value = null
        task.addOnCompleteListener {
            _busy.value = false
            _error.value = it.exception?.localizedMessage
        }
    }
}
