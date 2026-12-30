package com.fitsync.app.di

import com.fitsync.app.data.repository.FirestoreFoodLogRepository
import com.fitsync.app.domain.repository.FoodLogRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FoodLogRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindFoodLogRepository(
        repository: FirestoreFoodLogRepository,
    ): FoodLogRepository
}
