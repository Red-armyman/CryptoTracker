package com.cryptotracker.backend.controller

import com.cryptotracker.backend.dto.UserResponse
import com.cryptotracker.backend.service.UserService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController

@RestController
class UserController(
    val userService: UserService
) {
    @GetMapping("/api/users/{id}")
    fun getUser(@PathVariable id: Long): ResponseEntity<UserResponse> {
        val user = userService.findUser(id) ?: return ResponseEntity(
            null,
            HttpStatus.NOT_FOUND
        )

        val userId = user.id ?: return ResponseEntity(
            null,
            HttpStatus.INTERNAL_SERVER_ERROR
        )

        return ResponseEntity(
            UserResponse(id = userId, email = user.email),
            HttpStatus.OK
        )
    }
}