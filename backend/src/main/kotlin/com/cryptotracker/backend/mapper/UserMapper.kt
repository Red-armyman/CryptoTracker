package com.cryptotracker.backend.mapper

import com.cryptotracker.backend.dto.UserResponse
import com.cryptotracker.backend.entity.UserEntity

fun UserEntity.toUserResponse(): UserResponse {

    val userId = this.id ?: throw IllegalStateException()

    return UserResponse(id = userId, email = this.email)
}