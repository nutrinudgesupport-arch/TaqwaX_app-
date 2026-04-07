package com.taqwax.app.data.repository

import com.taqwax.app.data.local.db.dao.BlockedDomainDao
import com.taqwax.app.data.local.db.entity.BlockedDomainEntity
import com.taqwax.app.domain.repository.BlocklistRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class BlocklistRepositoryImpl @Inject constructor(
    private val dao: BlockedDomainDao,
) : BlocklistRepository {

    override suspend fun getBlockedDomains(): Set<String> =
        dao.getAllDomains().toSet()

    override suspend fun isDomainBlocked(domain: String): Boolean =
        dao.isDomainBlocked(domain)

    override suspend fun addCustomDomain(domain: String) {
        dao.insertDomain(
            BlockedDomainEntity(
                domain = domain.lowercase(),
                isCustom = true
            )
        )
    }

    override suspend fun removeCustomDomain(domain: String) {
        dao.deleteCustomDomain(domain.lowercase())
    }

    override fun getCustomDomains(): Flow<List<String>> =
        dao.getCustomDomains()

    override suspend fun updateBlocklist() {
        // Here we would typically fetch from a remote source like Firebase
        // and populate the DB. For now, it's left intentional for Phase 4 or Data sync.
    }

    override fun getBlocklistSize(): Flow<Int> =
        dao.getDomainCount()
}
