package com.sanani.rmflix

import android.app.Application
import android.content.Context
import coil3.ImageLoader
import coil3.SingletonImageLoader
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import javax.inject.Provider

@HiltAndroidApp
class RmflixApplication : Application(), SingletonImageLoader.Factory {

    @Inject
    lateinit var imageLoader: Provider<ImageLoader>

    // every AsyncImage uses the hilt provided loader with the shared okhttp client
    override fun newImageLoader(context: Context): ImageLoader = imageLoader.get()
}
