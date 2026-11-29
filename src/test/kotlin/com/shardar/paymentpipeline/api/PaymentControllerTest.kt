package com.shardar.paymentpipeline.api

import com.shardar.paymentpipeline.service.PaymentService
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.test.web.servlet.MockMvc
import kotlin.test.Test

/**
 * Slice test for PaymentController — @WebMvcTest loads only the web layer
 * (MUCH faster than @SpringBootTest). PaymentService is mocked.
 *
 * TODO (your call — add tests for each business scenario):
 *   - POST with valid body → 201 + PaymentResponse
 *   - POST with missing amount → 400 ProblemDetail
 *   - POST with negative amount → 400
 *   - POST with invalid currency → 400
 *   - POST with blank account → 400
 *   - POST with service throwing IllegalArgumentException → 400
 *   - POST with service throwing unexpected exception → 500
 */
@WebMvcTest(PaymentController::class)
class PaymentControllerTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @MockBean
    private lateinit var paymentService: PaymentService

    @Test
    fun `controller loads`() {
        // Placeholder — replace with real request assertions once PaymentService logic exists.
        // Example skeleton (uncomment and adapt):
        //
        // mockMvc.perform(
        //     MockMvcRequestBuilders.post("/api/v1/payments")
        //         .contentType(MediaType.APPLICATION_JSON)
        //         .content("""{"amount":100.00,"currency":"GBP","fromAccount":"ACC-001","toAccount":"ACC-002"}""")
        // )
        //     .andExpect(status().isCreated)
        //     .andExpect(jsonPath("$.paymentId").exists())
    }
}
