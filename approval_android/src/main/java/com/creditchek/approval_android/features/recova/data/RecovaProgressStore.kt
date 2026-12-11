package com.creditchek.approval_android.features.recova.data

import android.content.Context
import com.creditchek.approval_android.features.recova.data.models.RecovaMandate
import com.creditchek.approval_android.features.recova.data.models.TransferDestination
import com.google.gson.Gson

/** What the flow needs to reopen on the Transfer or Complete screen. Never holds the BVN or a key. */
internal data class RecovaProgress(
    val sessionId: String,
    val productName: String,
    val mandate: RecovaMandate,
    val destination: TransferDestination,
    val bankLogoUrl: String?,
    val paymentType: String,
    val linkedBankCount: Int,
    val transferConfirmed: Boolean
)

/**
 * The customer leaves the app to send the ₦50, and Android may kill it meanwhile. Saving
 * the authorised mandate stops them starting over and creating a second one.
 * One entry at a time, ignored for any other session, and cleared when the module finishes.
 */
internal class RecovaProgressStore(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences("creditchek_recova_progress", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun load(sessionId: String): RecovaProgress? {
        val saved = preferences.getString(KEY_PROGRESS, null) ?: return null
        return runCatching { gson.fromJson(saved, RecovaProgress::class.java) }
            .getOrNull()
            ?.takeIf { it.sessionId == sessionId }
    }

    fun save(progress: RecovaProgress) {
        val withoutBvn = progress.copy(mandate = progress.mandate.copy(bvn = null))
        preferences.edit().putString(KEY_PROGRESS, gson.toJson(withoutBvn)).apply()
    }

    fun clear() {
        preferences.edit().remove(KEY_PROGRESS).apply()
    }

    private companion object {
        const val KEY_PROGRESS = "progress"
    }
}
