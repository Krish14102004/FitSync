package com.fitsync.app.di

import com.fitsync.app.data.repository.FirestoreFavouriteFoodRepository
import com.fitsync.app.domain.repository.FavouriteFoodRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class FavouriteFoodRepositoryModule {
    @Binds
    @Singleton
    abstract fun bindFavouriteFoodRepository(
        repository: FirestoreFavouriteFoodRepository,
    ): FavouriteFoodRepository
}
