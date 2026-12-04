package com.sanani.rmflix.di

import android.content.Context
import android.content.SharedPreferences
import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import com.sanani.rmflix.BuildConfig
import com.sanani.rmflix.data.local.AccountLocalDataSource
import com.sanani.rmflix.data.local.EncryptedAccountStore
import com.sanani.rmflix.data.repository.AccountRepositoryImpl
import com.sanani.rmflix.data.repository.CharacterRepositoryImpl
import com.sanani.rmflix.data.service.CharacterService
import com.sanani.rmflix.domain.repository.AccountRepository
import com.sanani.rmflix.domain.repository.CharacterRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindCharacterRepository(impl: CharacterRepositoryImpl): CharacterRepository

    @Binds
    @Singleton
    abstract fun bindAccountRepository(impl: AccountRepositoryImpl): AccountRepository

    companion object {
        private const val BASE_URL = "https://rickandmortyapi.com/api/"
        private const val TIMEOUT_SECONDS = 20L

        @Provides
        @Singleton
        fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .apply {
                // body logging only in debug builds, with sensitive headers hidden
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor().apply {
                            level = HttpLoggingInterceptor.Level.BODY
                            redactHeader("Authorization")
                            redactHeader("Cookie")
                            redactHeader("Set-Cookie")
                        },
                    )
                }
            }
            .build()

        @Provides
        @Singleton
        fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        @Provides
        @Singleton
        fun provideCharacterService(retrofit: Retrofit): CharacterService = retrofit.create(CharacterService::class.java)

        // coil reuses the same okhttp client as retrofit
        @Provides
        @Singleton
        fun provideImageLoader(@ApplicationContext context: Context, okHttpClient: OkHttpClient): ImageLoader =
            ImageLoader.Builder(context)
                .components { add(OkHttpNetworkFetcherFactory(callFactory = { okHttpClient })) }
                .crossfade(true)
                .build()

        @Provides
        @Singleton
        @ProfilePreferences
        fun provideProfilePreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(AccountLocalDataSource.PROFILE_FILE_NAME, Context.MODE_PRIVATE)

        @Provides
        @Singleton
        @SecurePreferences
        fun provideSecurePreferences(@ApplicationContext context: Context): SharedPreferences =
            context.getSharedPreferences(EncryptedAccountStore.FILE_NAME, Context.MODE_PRIVATE)

        @Provides
        @IoDispatcher
        fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
    }
}
