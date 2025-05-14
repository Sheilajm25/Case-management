package com.shee.casemanagement.repositories

import com.shee.casemanagement.data.User
import kotlinx.coroutines.delay

class UserRepositoryImpl : UserRepository {

    private val users = mutableListOf<User>()
    private var nextId = 1

    override suspend fun register(username: String, email: String, password: String): Result<User> {
        delay(1000)

        if (users.any { it.username == username }) {
            return Result.failure(Exception("Username already exists"))
        }
        if (users.any { it.email == email }) {
            return Result.failure(Exception("Email already exists"))
        }

        val newUser = User(nextId++.toString(), username, email)
        users.add(newUser)
        return Result.success(newUser)
    }

    override suspend fun login(username: String, password: String): Result<User> {
        delay(1000)

        val user = users.find { it.username == username }
        return if (user != null) {
            Result.success(user)
        } else {
            Result.failure(Exception("Invalid username or password"))
        }
    }
}