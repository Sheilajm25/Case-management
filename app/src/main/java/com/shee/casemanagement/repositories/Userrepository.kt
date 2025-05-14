package com.shee.casemanagement.repositories

import com.shee.casemanagement.data.User

interface UserRepository {
    suspend fun register(username: String, email: String, password: String): Result<User>
    suspend fun login(username: String, password: String): Result<User>
}