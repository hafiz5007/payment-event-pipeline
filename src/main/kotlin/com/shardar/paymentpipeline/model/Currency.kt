package com.shardar.paymentpipeline.model

/**
 * Supported currencies for payments.
 *
 * TODO (your call): extend this list as business requirements demand.
 * Consider whether to accept all ISO 4217 codes dynamically (java.util.Currency.getAvailableCurrencies())
 * or keep a curated whitelist for safety. Whitelist is safer for banking contexts.
 */
enum class Currency {
    GBP,
    USD,
    EUR
}
