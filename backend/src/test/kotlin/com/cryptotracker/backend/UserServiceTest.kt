package com.cryptotracker.backend

import com.cryptotracker.backend.entity.UserEntity
import com.cryptotracker.backend.exception.EmailAlreadyExistsException
import com.cryptotracker.backend.repository.UserRepository
import com.cryptotracker.backend.service.UserService
import org.mockito.Mockito
import org.mockito.Mockito.verify
import org.junit.jupiter.api.assertThrows
import org.mockito.ArgumentCaptor
import org.mockito.Mockito.verifyNoMoreInteractions
import org.springframework.security.crypto.password.PasswordEncoder
import kotlin.test.Test
import kotlin.test.assertEquals

class UserServiceTest {

    private val userRepository = Mockito.mock(UserRepository::class.java)
    private val passwordEncoder = Mockito.mock(PasswordEncoder::class.java)
    private val userService = UserService(userRepository, passwordEncoder)

    @Test
    fun `регистрация отклоняется при занятом email`() {

        val existingUser =  UserEntity().apply {
            email = "bulka@mail.ru"
        }
        Mockito.`when`(userRepository.findByEmail("bulka@mail.ru"))
            .thenReturn(existingUser)

        assertThrows<EmailAlreadyExistsException> {
            userService.registerUser("bulka@mail.ru", "1234qwerty12345")
        }

        verify(userRepository).findByEmail("bulka@mail.ru")
        verifyNoMoreInteractions(userRepository)
    }

    @Test
    fun `при свободном email сервис передаёт на сохранение пользователя с хешем пароля`() {

        val rawPassword = "1234qwerty12345"
        val encodedPassword = "test-hash"
        val email = "bulka@mail.ru"

        Mockito.`when`(passwordEncoder.encode(rawPassword))
            .thenReturn(encodedPassword)

        userService.registerUser(email, rawPassword)

        val userCaptor = ArgumentCaptor.forClass(UserEntity::class.java)

        verify(userRepository).save(userCaptor.capture())

        assertEquals(encodedPassword, userCaptor.value.passwordHash)
        assertEquals(email, userCaptor.value.email)
    }
}