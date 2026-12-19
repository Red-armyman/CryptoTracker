package com.cryptotracker.backend.exception

import com.cryptotracker.backend.dto.ApiErrorResponse
import org.slf4j.LoggerFactory
import org.springframework.context.MessageSource
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import java.util.Locale

@RestControllerAdvice
class GlobalExceptionHandler(private val messageSource: MessageSource) {

    private val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(UserNotFoundException::class)
    fun handleUserNotFound() = createErrorResponseEntity("user_not_found", HttpStatus.NOT_FOUND)

    @ExceptionHandler(MethodArgumentTypeMismatchException::class, MethodArgumentNotValidException::class)
    fun handleBadRequest() = createErrorResponseEntity("bad_request", HttpStatus.BAD_REQUEST)

    @ExceptionHandler(EmailAlreadyExistsException::class)
    fun handleEmailAlreadyExists() = createErrorResponseEntity("conflict", HttpStatus.CONFLICT)

    @ExceptionHandler(Exception::class)
    fun handleUnexpectedException(ex: Exception): ResponseEntity<ApiErrorResponse> {

        logger.error("Ошибка при обработке HTTP-запроса", ex)

        return createErrorResponseEntity("server_error", HttpStatus.INTERNAL_SERVER_ERROR)
    }

    private fun createErrorResponseEntity(
        key: String,
        httpStatus: HttpStatus
    ): ResponseEntity<ApiErrorResponse> {

        val message = messageSource.getMessage(key, null, Locale.ROOT)

        return ResponseEntity(
            ApiErrorResponse(message),
            httpStatus
        )
    }
}