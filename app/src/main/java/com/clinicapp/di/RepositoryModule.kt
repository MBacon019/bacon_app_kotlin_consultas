// di/RepositoryModule.kt
package com.clinicapp.di

import com.clinicapp.data.repository.*
import com.clinicapp.domain.repository.*
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindAuthRepository        (impl: AuthRepositoryImpl        ): AuthRepository
    @Binds @Singleton abstract fun bindEspecialidadRepository(impl: EspecialidadRepositoryImpl): EspecialidadRepository
    @Binds @Singleton abstract fun bindMedicoRepository      (impl: MedicoRepositoryImpl      ): MedicoRepository
    @Binds @Singleton abstract fun bindPacienteRepository    (impl: PacienteRepositoryImpl    ): PacienteRepository
    @Binds @Singleton abstract fun bindHorarioRepository     (impl: HorarioRepositoryImpl     ): HorarioRepository
    @Binds @Singleton abstract fun bindCitaRepository        (impl: CitaRepositoryImpl        ): CitaRepository
    @Binds @Singleton abstract fun bindConsultaRepository    (impl: ConsultaRepositoryImpl    ): ConsultaRepository
    @Binds @Singleton abstract fun bindRecetaRepository      (impl: RecetaRepositoryImpl      ): RecetaRepository
}
