package com.finddiff.di

import com.finddiff.data.repository.ChallengeRepositoryImpl
import com.finddiff.data.repository.GameRepositoryImpl
import com.finddiff.data.repository.PreferencesRepositoryImpl
import com.finddiff.data.repository.ProgressionRepositoryImpl
import com.finddiff.domain.repository.ChallengeRepository
import com.finddiff.domain.repository.GameRepository
import com.finddiff.domain.repository.PreferencesRepository
import com.finddiff.domain.repository.ProgressionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository
    @Binds @Singleton abstract fun bindChallengeRepository(impl: ChallengeRepositoryImpl): ChallengeRepository
    @Binds @Singleton abstract fun bindProgressionRepository(impl: ProgressionRepositoryImpl): ProgressionRepository
    @Binds @Singleton abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
