package com.kidsshapescolors.di

import com.kidsshapescolors.data.repository.ChallengeRepositoryImpl
import com.kidsshapescolors.data.repository.GameRepositoryImpl
import com.kidsshapescolors.data.repository.PreferencesRepositoryImpl
import com.kidsshapescolors.data.repository.ProgressionRepositoryImpl
import com.kidsshapescolors.domain.repository.ChallengeRepository
import com.kidsshapescolors.domain.repository.GameRepository
import com.kidsshapescolors.domain.repository.PreferencesRepository
import com.kidsshapescolors.domain.repository.ProgressionRepository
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
