package com.shardar.paymentpipeline.api

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.net.URI

/**
 * Centralised exception → HTTP response mapping.
 *
 * Uses RFC 7807 Problem Details (Spring 6+ built-in ProblemDetail).
 * Every error response has a consistent shape — easier for clients to parse.
 *
 * TODO (your call — add handlers as your domain grows):
 *   - Custom exceptions like InsufficientFundsException → 422 Unprocessable Entity
 *   - DuplicatePaymentException → 409 Conflict
 *   - UpstreamServiceException → 502 Bad Gateway
 *   - Decide on your `type` URI scheme (e.g., https://api.yourcompany.com/problems/...)
 */
@RestControllerAdvice
class GlobalExceptionHandler {

    private val log = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ProblemDetail {
        val problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            "One or more fields failed validation"
        )
        problem.title = "Validation Error"
        problem.type = URI.create("https://api.shardar.com/problems/validation-error")

        val errors = ex.bindingResult.fieldErrors.associate {
            it.field to (it.defaultMessage ?: "Invalid value")
        }
        problem.setProperty("errors", errors)

        return problem
    }

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgument(ex: IllegalArgumentException): ProblemDetail {
        log.warn("Bad request: {}", ex.message)
        val problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.BAD_REQUEST,
            ex.message ?: "Invalid request"
        )
        problem.title = "Bad Request"
        problem.type = URI.create("https://api.shardar.com/problems/bad-request")
        return problem
    }

    // Catch-all — don't leak stack traces to clients.
    @ExceptionHandler(Exception::class)
    fun handleUnexpected(ex: Exception): ProblemDetail {
        log.error("Unhandled exception", ex)
        val problem = ProblemDetail.forStatusAndDetail(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred"
        )
        problem.title = "Internal Server Error"
        problem.type = URI.create("https://api.shardar.com/problems/internal-error")
        return problem
    }
}
