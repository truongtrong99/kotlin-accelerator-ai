package com.creative.aiquiz.data.service.user

interface UserService {
    suspend fun fetchAppUser(uuid: String): AppUser?
    suspend fun upsertUser(upsertUserRequest: UpsertUserRequest): Result<Unit>
}
