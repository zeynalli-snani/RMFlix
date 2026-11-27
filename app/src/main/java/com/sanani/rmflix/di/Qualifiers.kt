package com.sanani.rmflix.di

import javax.inject.Qualifier

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ProfilePreferences

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class SecurePreferences
