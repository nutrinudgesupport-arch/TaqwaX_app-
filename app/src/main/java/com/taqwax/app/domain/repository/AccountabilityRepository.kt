package com.taqwax.app.domain.repository

import kotlinx.coroutines.flow.Flow

interface AccountabilityRepository {
    suspend fun generateInviteCode(): String
    suspend fun linkPartner(inviteCode: String): Result<Unit>
    suspend fun notifyPartnerOfBypass(violationType: String): Result<Unit>
    fun getPartnerEmail(): Flow<String?>
}
