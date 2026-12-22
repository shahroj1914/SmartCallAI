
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

            val prefs = getSharedPreferences(
                "SmartCallAI", MODE_PRIVATE
            )

            val result = ScreeningEngine().evaluate(
                number,
                prefs.getStringSet("trusted_numbers", emptySet()) ?: emptySet(),
                prefs.getStringSet("blocked_numbers", emptySet()) ?: emptySet()
            )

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

            // Always allow incoming calls.
            val response = CallResponse.Builder()
                .setDisallowCall(false)
                .setRejectCall(false)
                .setSilenceCall(false)
                .build()

            respondToCall(callDetails, response)

            Log.d("SmartCallAI", "Call allowed: ${result.number}")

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
