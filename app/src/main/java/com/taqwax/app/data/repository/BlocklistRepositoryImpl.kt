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
        // Implement offline-first population of ultra-high priority NSFW domains
        // This ensures the custom heuristics and blocklists engage instantly without REST delays. 
        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // In a production live-sync, this would parse a Supabase JSON. 
                // As per strict offline-first mandates, we embed the core baseline.
                val baselineDomains = listOf(
                    "pornhub.com", "xvideos.com", "xnxx.com", "xhamster.com", 
                    "spankbang.com", "eporner.com", "redtube.com", "youporn.com",
                    "chaturbate.com", "stripchat.com", "bongacams.com", "cam4.com",
                    "onlyfans.com", "fansly.com", "manyvids.com", "clips4sale.com",
                    "rule34.xxx", "gelbooru.com", "danbooru.donmai.us", "sankakucomplex.com",
                    "nhentai.net", "fakku.net", "hitomi.la", "tsumino.com",
                    "livejasmine.com", "camsoda.com", "flirt4free.com", "jerkmate.com",
                    "hqporner.com", "beeg.com", "tube8.com", "tnaflix.com",
                    "motherless.com", "heavy-r.com", "kaotic.com", "bestgore.fun"
                )

                // Remove legacy default domains keeping custom ones untouched
                dao.deleteDefaultDomains()
                
                // Pack into highly optimized Room entities
                val entities = baselineDomains.map { domain -> 
                    BlockedDomainEntity(
                        domain = domain,
                        isCustom = false,
                        addedAt = System.currentTimeMillis()
                    )
                }
                
                // Batch insert into native local database (O(1) indexing)
                dao.insertDomains(entities)
                
            } catch (e: Exception) {
                // If offline write fails (out of space), gracefully skip
                e.printStackTrace()
            }
        }
    }

    override fun getBlocklistSize(): Flow<Int> =
        dao.getDomainCount()
}
