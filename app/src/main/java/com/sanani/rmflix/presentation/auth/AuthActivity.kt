package com.sanani.rmflix.presentation.auth

import android.content.Intent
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
import com.sanani.rmflix.presentation.main.MainActivity
import com.sanani.rmflix.presentation.session.SessionGateViewModel
import com.sanani.rmflix.presentation.theme.RmflixTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AuthActivity : ComponentActivity() {

    private val sessionGate: SessionGateViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RmflixTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val sessionState by sessionGate.sessionState.collectAsStateWithLifecycle()
                    when (sessionState) {
                        // nothing is shown until the stored session has been checked
                        null -> Unit
                        SessionStateDomainModel.SignedIn -> LaunchedEffect(Unit) { openMainActivity() }
                        SessionStateDomainModel.NoAccount -> AuthNavGraph(hasAccount = false, onSignedIn = ::openMainActivity)
                        SessionStateDomainModel.SignedOut -> AuthNavGraph(hasAccount = true, onSignedIn = ::openMainActivity)
                    }
                }
            }
        }
    }

    private fun openMainActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
