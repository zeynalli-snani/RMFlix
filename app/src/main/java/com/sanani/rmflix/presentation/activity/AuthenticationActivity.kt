package com.sanani.rmflix.presentation.activity

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sanani.rmflix.domain.model.SessionStateDomainModel
import com.sanani.rmflix.navigation.AuthNavGraph
import com.sanani.rmflix.navigation.navigateToMain
import com.sanani.rmflix.presentation.theme.RmflixTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AuthenticationActivity : ComponentActivity() {

    private val sessionViewModel: SessionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RmflixTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val state by sessionViewModel.state.collectAsStateWithLifecycle()
                    when {
                        state.isChecking -> Unit
                        // an active session goes straight to the main activity
                        state.session == SessionStateDomainModel.SignedIn -> LaunchedEffect(Unit) { navigateToMain() }
                        else -> AuthNavGraph(
                            hasAccount = state.session == SessionStateDomainModel.SignedOut,
                            onSignedIn = { navigateToMain() },
                        )
                    }
                }
            }
        }
    }
}
