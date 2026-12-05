package com.shardar.paymentpipeline.observability

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.MDC
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter
import java.util.UUID

/**
 * Servlet filter that attaches a correlation ID to every inbound HTTP request.
 *
 * Behaviour:
 *   1. If request has X-Correlation-ID header → use that (upstream origin wins)
 *   2. Otherwise generate a new UUID
 *   3. Put value in SLF4J MDC under key "correlationId"
 *   4. Set same value in response X-Correlation-ID header (so caller can log it)
 *   5. Clear MDC after request completes (prevents cross-request leaks on reused threads)
 *
 * Run order: HIGHEST_PRECEDENCE so it's the first filter, correlation ID
 * is present for every downstream log statement including security filters.
 *
 * Logs everywhere will include [correlationId] thanks to the logback pattern
 * defined in logback-spring.xml.
 *
 * TODO (your call):
 *   - If you adopt OpenTelemetry (W3C Trace Context), swap to the standard
 *     `traceparent` header and let MicrometerTracing manage the MDC
 *   - Consider accepting multiple header variants (X-Request-ID, X-Trace-Id, etc.)
 *     for interop with different upstream systems
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class CorrelationIdFilter : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val correlationId = request.getHeader(CorrelationIdConstants.HEADER_NAME)
            ?.takeIf { it.isNotBlank() }
            ?: UUID.randomUUID().toString()

        MDC.put(CorrelationIdConstants.MDC_KEY, correlationId)
        response.setHeader(CorrelationIdConstants.HEADER_NAME, correlationId)

        try {
            filterChain.doFilter(request, response)
        } finally {
            // Clear MDC to prevent leakage across requests on pooled threads
            MDC.remove(CorrelationIdConstants.MDC_KEY)
        }
    }
}
