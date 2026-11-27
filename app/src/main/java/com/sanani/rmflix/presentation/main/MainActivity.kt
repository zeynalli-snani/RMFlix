package com.sanani.rmflix.presentation.main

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
import com.sanani.rmflix.navigation.MainNavGraph
import com.sanani.rmflix.presentation.auth.AuthActivity
import com.sanani.rmflix.presentation.session.SessionGateViewModel
import com.sanani.rmflix.presentation.theme.RmflixTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val sessionGate: SessionGateViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RmflixTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val sessionState by sessionGate.sessionState.collectAsStateWithLifecycle()
                    when (sessionState) {
                        null -> Unit
                        SessionStateDomainModel.SignedIn -> MainNavGraph(onLoggedOut = ::openAuthActivity)
                        // no valid session, for example after process death with cleared data
                        else -> LaunchedEffect(Unit) { openAuthActivity() }
                    }
                }
            }
        }
    }

    // a fresh task drops every authenticated screen from the back stack
    private fun openAuthActivity() {
        val intent = Intent(this, AuthActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }
}
