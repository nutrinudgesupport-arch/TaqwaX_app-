package com.taqwax.app.data.repository

import com.taqwax.app.data.local.datastore.TaqwaXDataStore
import com.taqwax.app.domain.repository.AccountabilityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import timber.log.Timber
import java.util.UUID
import javax.inject.Inject

class AccountabilityRepositoryImpl @Inject constructor(
    private val dataStore: TaqwaXDataStore
) : AccountabilityRepository {

    override suspend fun generateInviteCode(): String {
        // Mock generation. In production, this calls Supabase Postgres RPC
        val code = UUID.randomUUID().toString().take(6).uppercase()
        Timber.d("Generated invite code: $code")
        return code
    }

    override suspend fun linkPartner(inviteCode: String): Result<Unit> {
        // Mock API call to verify code and link
        return Result.success(Unit)
    }

    override suspend fun notifyPartnerOfBypass(violationType: String): Result<Unit> {
        // Mock API call to Trigger Supabase Edge Function -> SendGrid Email
        Timber.w("Partner notified of bypass: $violationType")
        return Result.success(Unit)
    }

    override fun getPartnerEmail(): Flow<String?> {
        // Mock
        return flowOf(null)
    }
}
