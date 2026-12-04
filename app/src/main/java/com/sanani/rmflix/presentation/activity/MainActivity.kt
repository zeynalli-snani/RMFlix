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
import com.sanani.rmflix.navigation.MainNavGraph
import com.sanani.rmflix.navigation.navigateToAuthentication
import com.sanani.rmflix.presentation.theme.RmflixTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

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
                        state.session == SessionStateDomainModel.SignedIn -> MainNavGraph(onLoggedOut = { navigateToAuthentication() })
                        // no valid session, for example after process death with cleared data
                        else -> LaunchedEffect(Unit) { navigateToAuthentication() }
                    }
                }
            }
        }
    }
}
