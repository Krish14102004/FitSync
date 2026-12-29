package com.fitsync.app.di

import com.fitsync.app.data.repository.FirestoreWorkoutSessionRepository
import com.fitsync.app.domain.repository.WorkoutSessionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class WorkoutSessionRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindWorkoutSessionRepository(
        repository: FirestoreWorkoutSessionRepository,
    ): WorkoutSessionRepository
}
