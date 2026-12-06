package com.cryptotracker.backend.controller

import com.cryptotracker.backend.dto.UserResponse
import com.cryptotracker.backend.exception.UserNotFoundException
import com.cryptotracker.backend.service.UserService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

@RestController
class UserController(
    private val userService: UserService
) {
    @GetMapping("/api/users/{id}")
    fun getUser(@PathVariable id: Long): ResponseEntity<UserResponse> {
        val user = userService.findUser(id) ?: throw UserNotFoundException()

        val userId = user.id ?: throw IllegalStateException()

        return ResponseEntity(
            UserResponse(id = userId, email = user.email),
            HttpStatus.OK
        )
    }
}