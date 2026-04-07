package com.taqwax.app.data.local.db.dao

import androidx.room.*
import com.taqwax.app.data.local.db.entity.BlockedAppEntity
import com.taqwax.app.data.local.db.entity.BlockedDomainEntity
import com.taqwax.app.data.local.db.entity.ProtectionLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedAppDao {
    @Query("SELECT * FROM blocked_apps ORDER BY appName ASC")
    fun getAllBlockedApps(): Flow<List<BlockedAppEntity>>

    @Query("SELECT * FROM blocked_apps WHERE isBlocked = 1 ORDER BY appName ASC")
    fun getActivelyBlockedApps(): Flow<List<BlockedAppEntity>>

    @Query("SELECT packageName FROM blocked_apps WHERE isBlocked = 1")
    fun getBlockedPackageNames(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM blocked_apps WHERE packageName = :packageName AND isBlocked = 1)")
    suspend fun isAppBlocked(packageName: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(app: BlockedAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(apps: List<BlockedAppEntity>)

    @Query("UPDATE blocked_apps SET isBlocked = :blocked WHERE packageName = :packageName")
    suspend fun setAppBlocked(packageName: String, blocked: Boolean)

    @Delete
    suspend fun deleteApp(app: BlockedAppEntity)

    @Query("DELETE FROM blocked_apps")
    suspend fun deleteAll()
}

@Dao
interface BlockedDomainDao {
    @Query("SELECT domain FROM blocked_domains")
    suspend fun getAllDomains(): List<String>

    @Query("SELECT domain FROM blocked_domains WHERE isCustom = 1")
    fun getCustomDomains(): Flow<List<String>>

    @Query("SELECT COUNT(*) FROM blocked_domains")
    fun getDomainCount(): Flow<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM blocked_domains WHERE domain = :domain)")
    suspend fun isDomainBlocked(domain: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDomain(domain: BlockedDomainEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDomains(domains: List<BlockedDomainEntity>)

    @Query("DELETE FROM blocked_domains WHERE domain = :domain AND isCustom = 1")
    suspend fun deleteCustomDomain(domain: String)

    @Query("DELETE FROM blocked_domains WHERE isCustom = 0")
    suspend fun deleteDefaultDomains()
}

@Dao
interface ProtectionLogDao {
    @Query("SELECT * FROM protection_logs ORDER BY timestamp DESC LIMIT :limit")
    fun getRecentLogs(limit: Int = 100): Flow<List<ProtectionLogEntity>>

    @Query("SELECT * FROM protection_logs WHERE type = :type ORDER BY timestamp DESC LIMIT :limit")
    fun getLogsByType(type: String, limit: Int = 50): Flow<List<ProtectionLogEntity>>

    @Query("SELECT COUNT(*) FROM protection_logs WHERE type = :type")
    fun getCountByType(type: String): Flow<Int>

    @Insert
    suspend fun insertLog(log: ProtectionLogEntity)

    @Query("DELETE FROM protection_logs WHERE timestamp < :before")
    suspend fun deleteLogsBefore(before: Long)
}
