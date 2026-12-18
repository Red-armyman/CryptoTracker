package com.cryptotracker.backend.controller

import com.cryptotracker.backend.dto.RegisterRequest
import com.cryptotracker.backend.service.UserService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class AuthController(
    private val userService: UserService
) {
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/api/auth/register")
    fun registerUser(@Valid @RequestBody newUser: RegisterRequest) {
        userService.registerUser(
            newEmail = newUser.email,
            newPassword = newUser.password
        )
    }
}