package com.sanani.rmflix.di

import com.sanani.rmflix.domain.interactor.AuthInteractor
import com.sanani.rmflix.domain.interactor.AuthInteractorImpl
import com.sanani.rmflix.domain.interactor.CharacterBrowsingInteractor
import com.sanani.rmflix.domain.interactor.CharacterBrowsingInteractorImpl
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
    abstract fun bindAuthInteractor(impl: AuthInteractorImpl): AuthInteractor

    @Binds
    abstract fun bindCharacterBrowsingInteractor(impl: CharacterBrowsingInteractorImpl): CharacterBrowsingInteractor

    @Binds
    abstract fun bindProfileInteractor(impl: ProfileInteractorImpl): ProfileInteractor
}
