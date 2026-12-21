package com.example.smartcallai

import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log

class MyCallScreeningService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        try {
            if (callDetails.callDirection !=
                Call.Details.DIRECTION_INCOMING) return

            val number = callDetails.handle
                ?.schemeSpecificPart ?: ""

            val prefs = getSharedPreferences("SmartCallAI", MODE_PRIVATE)

            val trusted = prefs.getStringSet(
                "trusted_numbers", emptySet()
            ) ?: emptySet()

            val blocked = prefs.getStringSet(
                "blocked_numbers", emptySet()
            ) ?: emptySet()

            val result = ScreeningEngine().evaluate(
                number, trusted, blocked
            )

            val shouldBlock =
                result.decision == ScreeningDecision.BLOCK

            val history = prefs.getString("history", "") ?: ""

            val entry = listOf(
                result.number,
                System.currentTimeMillis().toString(),
                result.reason
            ).joinToString("|")

            prefs.edit().putString(
                "history",
                (entry + "\n" + history)
                    .lines()
                    .take(30)
                    .joinToString("\n")
            ).apply()

            val response = CallResponse.Builder()
                .setDisallowCall(shouldBlock)
                .setRejectCall(shouldBlock)
                .setSilenceCall(false)
                .build()

            respondToCall(callDetails, response)

            Log.d("SmartCallAI", "Screened: ${result.number}")

        } catch (e: Exception) {
            Log.e("SmartCallAI", "Screening error", e)

            respondToCall(
                callDetails,
                CallResponse.Builder()
                    .setDisallowCall(false)
                    .setRejectCall(false)
                    .setSilenceCall(false)
                    .build()
            )
        }
    }
}
