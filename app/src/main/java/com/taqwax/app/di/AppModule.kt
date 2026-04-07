package com.taqwax.app.di

import android.content.Context
import androidx.room.Room
import com.taqwax.app.data.local.datastore.TaqwaXDataStore
import com.taqwax.app.data.local.db.TaqwaXDatabase
import com.taqwax.app.data.local.db.dao.BlockedAppDao
import com.taqwax.app.data.local.db.dao.BlockedDomainDao
import com.taqwax.app.data.local.db.dao.ProtectionLogDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context = context

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): TaqwaXDataStore =
        TaqwaXDataStore(context)
}

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TaqwaXDatabase =
        Room.databaseBuilder(
            context,
            TaqwaXDatabase::class.java,
            TaqwaXDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideBlockedAppDao(db: TaqwaXDatabase): BlockedAppDao = db.blockedAppDao()

    @Provides
    fun provideBlockedDomainDao(db: TaqwaXDatabase): BlockedDomainDao = db.blockedDomainDao()

    @Provides
    fun provideProtectionLogDao(db: TaqwaXDatabase): ProtectionLogDao = db.protectionLogDao()
}
