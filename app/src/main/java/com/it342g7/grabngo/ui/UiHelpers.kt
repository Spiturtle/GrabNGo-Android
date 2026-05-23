package com.it342g7.grabngo.ui

import android.app.Activity
import android.widget.TextView
import android.widget.Toast
import com.it342g7.grabngo.R
import java.util.Locale

fun formatPrice(value: Double?): String = String.format(Locale.US, "\u20B1%.2f", value ?: 0.0)

fun Activity.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_LONG).show()
}

fun TextView.bindStatus(status: String?) {
    val normalized = status.orEmpty().ifBlank { "PENDING" }.uppercase(Locale.US)
    text = normalized.replace('_', ' ')
    when (normalized) {
        "READY", "COMPLETED" -> {
            setTextColor(context.getColor(R.color.grabngo_success))
            setBackgroundResource(R.drawable.bg_status_success)
        }
        "PREPARING", "PENDING" -> {
            setTextColor(context.getColor(R.color.grabngo_warning))
            setBackgroundResource(R.drawable.bg_status_warning)
        }
        "CANCELLED" -> {
            setTextColor(context.getColor(R.color.grabngo_error))
            setBackgroundResource(R.drawable.bg_status_error)
        }
        else -> {
            setTextColor(context.getColor(R.color.grabngo_muted))
            setBackgroundResource(R.drawable.bg_status_neutral)
        }
    }
}

fun initialsFrom(name: String, fallback: String): String {
    val source = name.ifBlank { fallback }.trim()
    if (source.isBlank()) return "GN"
    val parts = source.split(Regex("""\s+"""), limit = 2)
    return parts.mapNotNull { it.firstOrNull()?.uppercaseChar()?.toString() }
        .joinToString("")
        .take(2)
        .ifBlank { "GN" }
}
