package com.example.appscheduler.ui.scheduledetail

sealed class DataStatus {
    data object SaveSuccess : DataStatus()
    data class SaveError(val message: String) : DataStatus()
    data object DeleteSuccess : DataStatus()
    data class DeleteError(val message: String) : DataStatus()
    data object Idle : DataStatus()  // Optional, to represent no state
}

