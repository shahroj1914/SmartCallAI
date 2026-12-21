package com.example.smartcallai

enum class ScreeningDecision {
    ALLOW, BLOCK, REVIEW
}

data class ScreeningResult(
    val number: String,
    val decision: ScreeningDecision,
    val reason: String
)

class ScreeningEngine {
    fun evaluate(
        number: String,
        trusted: Set<String>,
        blocked: Set<String>
    ): ScreeningResult {
        val value = number.trim()

        return when {
            value in trusted ->
                ScreeningResult(value, ScreeningDecision.ALLOW, "Trusted contact")

            value in blocked ->
                ScreeningResult(value, ScreeningDecision.BLOCK, "Blocked by user")

            value.isBlank() ->
                ScreeningResult("Unknown", ScreeningDecision.REVIEW, "Private caller")

            else ->
                ScreeningResult(value, ScreeningDecision.REVIEW, "Unknown caller")
        }
    }
}
