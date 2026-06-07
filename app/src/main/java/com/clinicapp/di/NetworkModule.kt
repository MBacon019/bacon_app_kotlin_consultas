// di/NetworkModule.kt
package com.clinicapp.di

import com.clinicapp.BuildConfig
import com.clinicapp.data.local.TokenDataStore
import com.clinicapp.data.remote.api.*
import com.clinicapp.data.remote.interceptor.AuthInterceptor
import com.clinicapp.data.remote.interceptor.BearerTokenInterceptor
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides @Singleton
    fun provideLoggingInterceptor() = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    @Provides @Singleton
    fun provideOkHttpClient(
        tokenDataStore: TokenDataStore,
        authInterceptor: AuthInterceptor,
        logging: HttpLoggingInterceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        .authenticator(authInterceptor)                          // renueva el token en 401
        .addInterceptor(BearerTokenInterceptor(tokenDataStore))  // añade Bearer a cada request
        .addInterceptor(logging)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    @Provides @Singleton
    fun provideRetrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    @Provides @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)

    @Provides @Singleton
    fun provideEspecialidadApi(retrofit: Retrofit): EspecialidadApi =
        retrofit.create(EspecialidadApi::class.java)

    @Provides @Singleton
    fun provideMedicoApi(retrofit: Retrofit): MedicoApi =
        retrofit.create(MedicoApi::class.java)

    @Provides @Singleton
    fun providePacienteApi(retrofit: Retrofit): PacienteApi =
        retrofit.create(PacienteApi::class.java)

    @Provides @Singleton
    fun provideHorarioApi(retrofit: Retrofit): HorarioApi =
        retrofit.create(HorarioApi::class.java)

    @Provides @Singleton
    fun provideCitaApi(retrofit: Retrofit): CitaApi =
        retrofit.create(CitaApi::class.java)

    @Provides @Singleton
    fun provideConsultaApi(retrofit: Retrofit): ConsultaApi =
        retrofit.create(ConsultaApi::class.java)

    @Provides @Singleton
    fun provideRecetaApi(retrofit: Retrofit): RecetaApi =
        retrofit.create(RecetaApi::class.java)
}
