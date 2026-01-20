package com.creative.aiquiz.biz.service.user

/**
 * Created by dan on 1/1/26
 *
 * Copyright © 2026 Dan Tech. All rights reserved.
 */

interface UserService {
    suspend fun fetchAppUser(uuid: String): AppUser?
    suspend fun upsertUser(upsertUserRequest: UpsertUserRequest): Result<Unit>
}