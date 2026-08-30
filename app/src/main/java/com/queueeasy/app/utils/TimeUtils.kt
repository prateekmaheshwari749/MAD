package com.queueeasy.app.utils

import android.text.format.DateUtils

object TimeUtils {
    fun getRelativeTime(timestamp: Long): String {
        return DateUtils.getRelativeTimeSpanString(
            timestamp,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS
        ).toString()
    }
}
