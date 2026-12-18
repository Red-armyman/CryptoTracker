package com.cryptotracker.backend

import com.cryptotracker.backend.config.SecurityConfig
import com.cryptotracker.backend.controller.AuthController
import com.cryptotracker.backend.service.UserService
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

        mockMvc.post("/api/auth/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"bulka@mail.ru", "password":"1234qwerty12345"}"""
        }.andExpect {
            status { isCreated() }
            content { string("") }
        }

        verify(userService).registerUser(
            newEmail = "bulka@mail.ru",
            newPassword = "1234qwerty12345"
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
}