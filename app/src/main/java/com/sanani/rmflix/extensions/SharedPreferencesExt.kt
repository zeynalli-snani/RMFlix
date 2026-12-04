package com.sanani.rmflix.extensions

import android.content.SharedPreferences

// writes synchronously and tells if the write reached disk, call off the main thread
inline fun SharedPreferences.commitEdits(block: SharedPreferences.Editor.() -> Unit): Boolean =
    edit().apply(block).commit()
