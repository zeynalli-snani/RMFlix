package com.sanani.rmflix.di

import com.sanani.rmflix.domain.interactor.Authenticator
import com.sanani.rmflix.domain.interactor.AuthenticatorImpl
import com.sanani.rmflix.domain.interactor.CharacterInteractor
import com.sanani.rmflix.domain.interactor.CharacterInteractorImpl
import com.sanani.rmflix.domain.interactor.ProfileInteractor
import com.sanani.rmflix.domain.interactor.ProfileInteractorImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DomainModule {

    @Binds
    abstract fun bindAuthenticator(impl: AuthenticatorImpl): Authenticator

    @Binds
    abstract fun bindCharacterInteractor(impl: CharacterInteractorImpl): CharacterInteractor

    @Binds
    abstract fun bindProfileInteractor(impl: ProfileInteractorImpl): ProfileInteractor
}
