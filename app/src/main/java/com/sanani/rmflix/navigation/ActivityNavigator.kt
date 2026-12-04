package com.sanani.rmflix.navigation

import android.app.Activity
import android.content.Intent
import com.sanani.rmflix.presentation.activity.AuthenticationActivity
import com.sanani.rmflix.presentation.activity.MainActivity

// opens the main activity with an explicit intent and closes the authentication one
fun Activity.navigateToMain() {
    startActivity(Intent(this, MainActivity::class.java))
    finish()
}

// a fresh task drops every authenticated screen from the back stack
fun Activity.navigateToAuthentication() {
    val intent = Intent(this, AuthenticationActivity::class.java)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
    startActivity(intent)
    finish()
}
