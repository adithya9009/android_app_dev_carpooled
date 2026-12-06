package com.adithya.carpooled.domain.repository

import com.adithya.carpooled.domain.model.UserProfile
import kotlinx.coroutines.flow.StateFlow

interface UserRepository {
    fun observeUsers(): StateFlow<List<UserProfile>>
    suspend fun getUser(id: String): UserProfile?
}
