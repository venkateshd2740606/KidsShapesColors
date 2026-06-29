package com.kidsshapescolors.di

import android.content.Context
import androidx.room.Room
import com.kidsshapescolors.data.local.database.KidsShapesColorsDatabase
import com.kidsshapescolors.data.local.database.dao.AchievementDao
import com.kidsshapescolors.data.local.database.dao.ChallengeDao
import com.kidsshapescolors.data.local.database.dao.EconomyDao
import com.kidsshapescolors.data.local.database.dao.GameDao
import com.kidsshapescolors.data.local.database.dao.ProfileDao
import com.kidsshapescolors.data.local.database.dao.StatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): KidsShapesColorsDatabase =
        Room.databaseBuilder(context, KidsShapesColorsDatabase::class.java, "kidsshapescolors.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: KidsShapesColorsDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: KidsShapesColorsDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: KidsShapesColorsDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: KidsShapesColorsDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: KidsShapesColorsDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: KidsShapesColorsDatabase): ProfileDao = db.profileDao()
}
