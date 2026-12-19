package com.cryptotracker.backend

import com.cryptotracker.backend.config.SecurityConfig
import com.cryptotracker.backend.controller.AuthController
import com.cryptotracker.backend.exception.EmailAlreadyExistsException
import com.cryptotracker.backend.service.UserService
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post
import org.springframework.http.MediaType
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoInteractions
import kotlin.test.Test

@WebMvcTest(AuthController::class)
@Import(SecurityConfig::class)
class AuthControllerTest {

    @MockitoBean
    lateinit var userService: UserService

    @Autowired
    lateinit var mockMvc: MockMvc

    @Test
    fun `гость может отправить запрос регистрации без CSRF-токена`() {

        val rawPassword = "1234qwerty12345"
        val email = "bulka@mail.ru"

        mockMvc.post("/api/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"$email", "password":"$rawPassword"}"""
        }.andExpect {
            status { isCreated() }
            content { string("") }
        }

        verify(userService).registerUser(
            newEmail = email,
            newPassword = rawPassword
        )
    }

    @Test
    fun `регистрация отклоняется при пароле короче 15 символов`() {
        mockMvc.post("/api/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"bulka@mail.ru", "password":"1234qwerty1234"}"""
        }.andExpect {
            status { isBadRequest() }
        }

        verifyNoInteractions(userService)
    }

    @Test
    fun `регистрация отклоняется при некорректном формате email`() {
        mockMvc.post("/api/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"bulka.mail.ru", "password":"1234qwerty1234"}"""
        }.andExpect {
            status { isBadRequest() }
        }

        verifyNoInteractions(userService)
    }

    @Test
    fun `регистрация отклоняется при пароле длиннее 128 символов`() {

        val tooLongPassword = "a".repeat(129)

        mockMvc.post("/api/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"bulka@mail.ru", "password":"$tooLongPassword"}"""
        }.andExpect {
            status { isBadRequest() }
        }

        verifyNoInteractions(userService)
    }

    @Test
    fun `регистрация допускает пароль длиной 128 символов`() {

        val maxLengthPassword = "a".repeat(128)

        mockMvc.post("/api/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"bulka@mail.ru", "password":"$maxLengthPassword"}"""
        }.andExpect {
            status { isCreated() }
            content { string("") }
        }

        verify(userService).registerUser(newEmail = "bulka@mail.ru", newPassword = maxLengthPassword)
    }

    @Test
    fun `регистрация отклоняется при пароле только из пробелов`() {

        val blankPassword = " ".repeat(15)

        mockMvc.post("/api/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"bulka@mail.ru", "password":"$blankPassword"}"""
        }.andExpect {
            status { isBadRequest() }
        }

        verifyNoInteractions(userService)
    }

    @Test
    fun `регистрация отклоняется при пустом email`() {

        mockMvc.post("/api/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"", "password":"1234qwerty12345"}"""
        }.andExpect {
            status { isBadRequest() }
        }

        verifyNoInteractions(userService)
    }

    @Test
    fun `регистрация отклоняется при email длиннее 254 символов`() {

        val tooLongEmail = "a".repeat(50) +
                "@" +
                "q".repeat(50) +
                "."  +
                "w".repeat(50) +
                "."  +
                "e".repeat(50) +
                "."  +
                "r".repeat(51)

        mockMvc.post("/api/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"$tooLongEmail", "password":"1234qwerty12345"}"""
        }.andExpect {
            status { isBadRequest() }
        }

        verifyNoInteractions(userService)
    }

    @Test
    fun `регистрация допускает email длиной 254 символа`() {

        val longEmail = "a".repeat(50) +
                "@" +
                "q".repeat(50) +
                "."  +
                "w".repeat(50) +
                "."  +
                "e".repeat(50) +
                "."  +
                "r".repeat(50)

        mockMvc.post("/api/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"$longEmail", "password":"1234qwerty12345"}"""
        }.andExpect {
            status { isCreated() }
            content { string("") }
        }

        verify(userService).registerUser(newEmail = longEmail, newPassword = "1234qwerty12345")
    }

    @Test
    fun `регистрация возвращает 409 при занятом email`() {

        val rawPassword = "1234qwerty12345"
        val email = "bulka@mail.ru"

        Mockito.doAnswer { throw EmailAlreadyExistsException()}
            .`when`(userService)
            .registerUser(email, rawPassword)

        mockMvc.post("/api/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"$email", "password":"$rawPassword"}"""
        }.andExpect {
            status { isConflict() }
            jsonPath("$.message") { value("Пользователь с таким email уже существует")}
        }
    }
}