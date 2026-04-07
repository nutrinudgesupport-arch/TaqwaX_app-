package com.taqwax.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.taqwax.app.data.local.db.dao.BlockedAppDao
import com.taqwax.app.data.local.db.dao.BlockedDomainDao
import com.taqwax.app.data.local.db.dao.ProtectionLogDao
import com.taqwax.app.data.local.db.entity.BlockedAppEntity
import com.taqwax.app.data.local.db.entity.BlockedDomainEntity
import com.taqwax.app.data.local.db.entity.ProtectionLogEntity

@Database(
    entities = [
        BlockedAppEntity::class,
        BlockedDomainEntity::class,
        ProtectionLogEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class TaqwaXDatabase : RoomDatabase() {
    abstract fun blockedAppDao(): BlockedAppDao
    abstract fun blockedDomainDao(): BlockedDomainDao
    abstract fun protectionLogDao(): ProtectionLogDao

    companion object {
        const val DATABASE_NAME = "taqwax_db"
    }
}
