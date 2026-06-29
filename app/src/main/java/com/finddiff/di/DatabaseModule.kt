package com.finddiff.di

import android.content.Context
import androidx.room.Room
import com.finddiff.data.local.database.FindDiffDatabase
import com.finddiff.data.local.database.dao.AchievementDao
import com.finddiff.data.local.database.dao.ChallengeDao
import com.finddiff.data.local.database.dao.EconomyDao
import com.finddiff.data.local.database.dao.GameDao
import com.finddiff.data.local.database.dao.ProfileDao
import com.finddiff.data.local.database.dao.StatsDao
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
    fun provideDatabase(@ApplicationContext context: Context): FindDiffDatabase =
        Room.databaseBuilder(context, FindDiffDatabase::class.java, "finddiff.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: FindDiffDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: FindDiffDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: FindDiffDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: FindDiffDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: FindDiffDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: FindDiffDatabase): ProfileDao = db.profileDao()
}
