package com.kulczycki.piotr.lifemanager.domainModels

import kotlinx.datetime.Instant

interface TaskRepetition {
    fun shouldRescheduleTime(lstActivationTime: Instant): Boolean
}

data class WeeklyRepetition(
    val weekDays: List<Int>, // 1-7 for Monday-Sunday
    val timeOfDay: String // "HH:mm" format
) : TaskRepetition {
    override fun shouldRescheduleTime(lstActivationTime: Instant): Boolean {
        // Implementation to determine if the task should be rescheduled
        TODO("Not yet implemented")
    }
}

data class MonthlyRepetition(
    val dayOfMonth: List<Int>, // 1-31
    val timeOfDay: String // "HH:mm" format
) : TaskRepetition {
    override fun shouldRescheduleTime(lstActivationTime: Instant): Boolean {
        // Implementation to determine if the task should be rescheduled
        TODO("Not yet implemented")
    }
}

data class CustomRepetition(
    val intervalInDays: Int,
    val timeOfDay: String // "HH:mm" format
) : TaskRepetition {
    override fun shouldRescheduleTime(lstActivationTime: Instant): Boolean {
        // Implementation to determine if the task should be rescheduled
        TODO("Not yet implemented")
    }
}