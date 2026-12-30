package com.fitsync.app.di

import com.fitsync.app.data.repository.PreferencesGymReminderRepository
import com.fitsync.app.domain.repository.GymReminderRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class GymReminderRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindGymReminderRepository(
        repository: PreferencesGymReminderRepository,
    ): GymReminderRepository
}
