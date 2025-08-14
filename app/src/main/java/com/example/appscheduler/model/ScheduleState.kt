package com.example.appscheduler.model

enum class ScheduleState(val value: Int) {
    PENDING(0),
    SUCCESSFUL(1),
    FAILED(2);

    companion object {
        fun fromInt(value: Int) = entries.firstOrNull { it.value == value } ?: PENDING
    }
}