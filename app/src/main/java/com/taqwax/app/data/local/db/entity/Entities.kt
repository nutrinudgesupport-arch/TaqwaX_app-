package com.taqwax.app.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_apps")
data class BlockedAppEntity(
    @PrimaryKey
    val packageName: String,
    val appName: String,
    val isBlocked: Boolean = true,
    val category: String = "OTHER",
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "blocked_domains")
data class BlockedDomainEntity(
    @PrimaryKey
    val domain: String,
    val isCustom: Boolean = false,
    val category: String = "adult",
    val addedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "protection_logs")
data class ProtectionLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: String, // "SITE_BLOCKED", "APP_BLOCKED", "URGE_DEFEATED", "VPN_DISCONNECTED", "BYPASS_ATTEMPT"
    val detail: String = "",
    val timestamp: Long = System.currentTimeMillis(),
)
