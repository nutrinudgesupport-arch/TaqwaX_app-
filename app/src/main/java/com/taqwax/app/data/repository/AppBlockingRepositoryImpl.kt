package com.taqwax.app.data.repository

import com.taqwax.app.data.local.db.dao.BlockedAppDao
import com.taqwax.app.data.local.db.entity.BlockedAppEntity
import com.taqwax.app.domain.model.AppCategory
import com.taqwax.app.domain.model.BlockedApp
import com.taqwax.app.domain.repository.AppBlockingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AppBlockingRepositoryImpl @Inject constructor(
    private val dao: BlockedAppDao,
) : AppBlockingRepository {

    override fun getBlockedApps(): Flow<List<BlockedApp>> = 
        dao.getActivelyBlockedApps().map { entities -> 
            entities.map { it.toDomain() } 
        }

    override fun getInstalledApps(): Flow<List<BlockedApp>> =
        dao.getAllBlockedApps().map { entities -> 
            entities.map { it.toDomain() } 
        }

    override suspend fun setAppBlocked(packageName: String, blocked: Boolean) {
        dao.setAppBlocked(packageName, blocked)
    }

    override suspend fun setAppsBlocked(packageNames: List<String>, blocked: Boolean) {
        packageNames.forEach { pkg ->
            dao.setAppBlocked(pkg, blocked)
        }
    }

    override suspend fun isAppBlocked(packageName: String): Boolean =
        dao.isAppBlocked(packageName)

    override fun getBlockedPackageNames(): Flow<Set<String>> =
        dao.getBlockedPackageNames().map { it.toSet() }

    private fun BlockedAppEntity.toDomain() = BlockedApp(
        packageName = packageName,
        appName = appName,
        isBlocked = isBlocked,
        category = try { AppCategory.valueOf(category) } catch (e: Exception) { AppCategory.OTHER }
    )
}
