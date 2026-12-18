package com.cryptotracker.backend.service

import com.cryptotracker.backend.entity.UserEntity
import com.cryptotracker.backend.exception.EmailAlreadyExistsException
import com.cryptotracker.backend.repository.UserRepository
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder
) {

    fun findUser(id: Long): UserEntity? {
        return userRepository.findById(id).orElse(null)
    }

    @Transactional
    fun registerUser(newEmail: String, newPassword: String) {

        if (userRepository.findByEmail(email = newEmail) != null) throw EmailAlreadyExistsException()
        val newPasswordHash = passwordEncoder.encode(newPassword)

        val newUser = UserEntity().apply {
            email = newEmail
            passwordHash = checkNotNull(newPasswordHash)
        }

        userRepository.save(newUser)
    }
}