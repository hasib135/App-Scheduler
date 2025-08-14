package com.example.appscheduler.util

import androidx.room.TypeConverter
import com.example.appscheduler.model.ScheduleState

class ScheduleStateConverter {
    @TypeConverter
    fun fromScheduleState(state: ScheduleState): Int {
        return state.value
    }

    @TypeConverter
    fun toScheduleState(value: Int): ScheduleState {
        return ScheduleState.fromInt(value)
    }
}