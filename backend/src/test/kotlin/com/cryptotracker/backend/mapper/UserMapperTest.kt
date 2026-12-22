package com.cryptotracker.backend.mapper

import com.cryptotracker.backend.entity.UserEntity
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class UserMapperTest {
    @Test
    fun `корректное преобразование UserEntity в UserResponse`() {
        val user = UserEntity().apply {
            id = 1L
            email = "bulka@mail.ru"
            passwordHash = "test"
        }

        val userDto = user.toUserResponse()

        assertEquals(user.id, userDto.id)
        assertEquals(user.email, userDto.email)
    }

    @Test
    fun `выбрасывается исключение при отсутствии id`() {
        val user = UserEntity().apply {
            email = "bulka@mail.ru"
            passwordHash = "test"
        }

        assertFailsWith<IllegalStateException>{
            user.toUserResponse()
        }
    }
}