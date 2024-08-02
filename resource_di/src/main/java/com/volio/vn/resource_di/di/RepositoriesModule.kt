package com.volio.vn.resource_di.di

import com.volio.vn.data.repositories.dummy.DummyRepository
import com.volio.vn.data.repositories.dummy.DummyRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object RepositoriesModule {

    @Provides
    @Singleton
    fun provideDummyRepository(repository: DummyRepositoryImpl): DummyRepository {
        return repository
    }



}