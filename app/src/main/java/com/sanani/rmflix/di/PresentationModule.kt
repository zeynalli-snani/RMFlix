package com.sanani.rmflix.di

import com.sanani.rmflix.presentation.reducer.HomeReducer
import com.sanani.rmflix.presentation.reducer.LoginReducer
import com.sanani.rmflix.presentation.reducer.ProfileReducer
import com.sanani.rmflix.presentation.reducer.RegistrationReducer
import com.sanani.rmflix.presentation.reducer.SessionReducer
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

// each view model gets its own reducer instance
@Module
@InstallIn(ViewModelComponent::class)
object PresentationModule {

    @Provides
    @ViewModelScoped
    fun provideRegistrationReducer(): RegistrationReducer = RegistrationReducer()

    @Provides
    @ViewModelScoped
    fun provideLoginReducer(): LoginReducer = LoginReducer()

    @Provides
    @ViewModelScoped
    fun provideHomeReducer(): HomeReducer = HomeReducer()

    @Provides
    @ViewModelScoped
    fun provideProfileReducer(): ProfileReducer = ProfileReducer()

    @Provides
    @ViewModelScoped
    fun provideSessionReducer(): SessionReducer = SessionReducer()
}
