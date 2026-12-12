package com.catalogue.data.di

import com.catalogue.data.repository.CatalogRepositoryImpl
import com.catalogue.data.repository.EnquiryRepositoryImpl
import com.catalogue.domain.repository.CatalogRepository
import com.catalogue.domain.repository.EnquiryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCatalogRepository(impl: CatalogRepositoryImpl): CatalogRepository

    @Binds
    @Singleton
    abstract fun bindEnquiryRepository(impl: EnquiryRepositoryImpl): EnquiryRepository
}
