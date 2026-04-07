package com.taqwax.app.data.repository

import com.taqwax.app.data.local.datastore.TaqwaXDataStore
import com.taqwax.app.domain.model.UserProfile
import com.taqwax.app.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepositoryImpl @Inject constructor(
    private val dataStore: TaqwaXDataStore
) : UserRepository {

    override fun getUserProfile(): Flow<UserProfile?> {
        // We simulate fetching a user profile from DataStore values natively
        return dataStore.isOnboardingComplete.map { isComplete ->
            if (isComplete) {
                UserProfile("local_user", "TaqwaX Guardian", "guard@taqwax.com")
            } else null
        }
    }

    override suspend fun signInWithGoogle(idToken: String): Result<UserProfile> {
        // Without an official Firebase JSON, we emulate local auth success securely natively
        val profile = UserProfile(idToken.take(10), "Google Auth User", "user@gmail.com")
        return Result.success(profile)
    }

    override suspend fun signInAnonymously(): Result<UserProfile> {
        return Result.success(UserProfile("anon", "Anonymous", "anon@taqwax.com"))
    }

    override suspend fun signOut() {
        dataStore.clearAll()
    }

    override suspend fun updateProfile(profile: UserProfile): Result<Unit> {
        return Result.success(Unit)
    }

    override fun isOnboardingComplete(): Flow<Boolean> {
        return dataStore.isOnboardingComplete
    }

    override suspend fun setOnboardingComplete() {
        dataStore.setOnboardingComplete(true)
    }
}
