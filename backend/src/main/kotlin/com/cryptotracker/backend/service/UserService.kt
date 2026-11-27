package com.cryptotracker.backend.service

import com.cryptotracker.backend.entity.UserEntity
import com.cryptotracker.backend.repository.UserRepository
import org.springframework.stereotype.Service

@Service
class UserService(private val userRepository: UserRepository) {

    fun findUser(id: Long): UserEntity? {
        return userRepository.findById(id).orElse(null)
    }
}