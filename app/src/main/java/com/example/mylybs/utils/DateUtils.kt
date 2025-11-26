package com.example.mylybs.utils

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private const val DATE_FORMAT = "dd/MM/yyyy"
    private const val DATE_TIME_FORMAT = "dd/MM/yyyy HH:mm"

    fun getCurrentDate(): String {
        val sdf = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
        return sdf.format(Date())
    }

    fun getCurrentDateTime(): String {
        val sdf = SimpleDateFormat(DATE_TIME_FORMAT, Locale.getDefault())
        return sdf.format(Date())
    }

    fun formatDate(date: String): String {
        return try {
            val parser = SimpleDateFormat(DATE_FORMAT, Locale.getDefault())
            val formatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            formatter.format(parser.parse(date) ?: Date())
        } catch (e: Exception) {
            date
        }
    }
}