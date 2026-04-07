package com.taqwax.app.di

import com.taqwax.app.data.repository.AccountabilityRepositoryImpl
import com.taqwax.app.data.repository.AppBlockingRepositoryImpl
import com.taqwax.app.data.repository.BlocklistRepositoryImpl
import com.taqwax.app.data.repository.ProtectionRepositoryImpl
import com.taqwax.app.domain.repository.AccountabilityRepository
import com.taqwax.app.domain.repository.AppBlockingRepository
import com.taqwax.app.domain.repository.BlocklistRepository
import com.taqwax.app.domain.repository.ProtectionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindAppBlockingRepository(
        impl: AppBlockingRepositoryImpl
    ): AppBlockingRepository

    @Binds
    abstract fun bindBlocklistRepository(
        impl: BlocklistRepositoryImpl
    ): BlocklistRepository

    @Binds
    abstract fun bindProtectionRepository(
        impl: ProtectionRepositoryImpl
    ): ProtectionRepository

    @Binds
    abstract fun bindAccountabilityRepository(
        impl: AccountabilityRepositoryImpl
    ): AccountabilityRepository

    @Binds
    abstract fun bindBillingRepository(
        impl: com.taqwax.app.data.repository.BillingRepositoryImpl
    ): com.taqwax.app.domain.repository.BillingRepository

    @Binds
    abstract fun bindNightLockRepository(
        impl: com.taqwax.app.data.repository.NightLockRepositoryImpl
    ): com.taqwax.app.domain.repository.NightLockRepository

    @Binds
    abstract fun bindUninstallRepository(
        impl: com.taqwax.app.data.repository.UninstallRepositoryImpl
    ): com.taqwax.app.domain.repository.UninstallRepository

    @Binds
    abstract fun bindUserRepository(
        impl: com.taqwax.app.data.repository.UserRepositoryImpl
    ): com.taqwax.app.domain.repository.UserRepository

    @Binds
    abstract fun bindPreferencesRepository(
        impl: com.taqwax.app.data.repository.PreferencesRepositoryImpl
    ): com.taqwax.app.domain.repository.PreferencesRepository
}
