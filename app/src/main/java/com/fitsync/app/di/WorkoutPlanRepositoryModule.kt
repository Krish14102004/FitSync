package com.fitsync.app.di

import com.fitsync.app.data.repository.FirestoreWorkoutPlanRepository
import com.fitsync.app.domain.repository.WorkoutPlanRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class WorkoutPlanRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindWorkoutPlanRepository(
        repository: FirestoreWorkoutPlanRepository,
    ): WorkoutPlanRepository
}
