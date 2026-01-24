package com.creative.aiquiz.data.service.user

import com.creative.aiquiz.core.dispatchers.QzDispatchers
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.withContext
import timber.log.Timber

class UserServiceSupabaseImpl(
    private val supabaseClient: SupabaseClient,
    private val dispatchers: QzDispatchers
) : UserService {
    companion object {
        private const val TAG = "UserServiceSupabaseImpl"
    }

    override suspend fun fetchAppUser(uuid: String): AppUser? = withContext(dispatchers.io) {
        runCatching {
            supabaseClient.from("users")
                .select {
                    filter {
                        eq("auth_uuid", uuid)
                    }
                }
                .decodeSingleOrNull<SupabaseUser>()?.toAppUser()
        }.getOrElse {
            Timber.tag(TAG).e(it)
            null
        }
    }

    override suspend fun upsertUser(upsertUserRequest: UpsertUserRequest) = withContext(dispatchers.io) {
        runCatching {
            supabaseClient.from("users").upsert(upsertUserRequest) {
                onConflict = "auth_uuid"
            }
        }.fold(
            onSuccess = {
                Timber.tag(TAG).d("Successfully upserted user: $upsertUserRequest")
                Result.success(Unit)
            },
            onFailure = { e ->
                Timber.tag(TAG).e(e, "Failed to upsert user: $upsertUserRequest")
                Result.failure(e)
            }
        )
    }
}
