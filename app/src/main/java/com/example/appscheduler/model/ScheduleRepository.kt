package com.example.appscheduler.model

import android.content.Context

class ScheduleRepository private constructor(private val dao: ScheduleDao) {
    companion object {
        @Volatile
        private var INSTANCE: ScheduleRepository? = null

        fun getInstance(context: Context): ScheduleRepository {
            return INSTANCE ?: synchronized(this) {
                val instance = ScheduleRepository(
                    ScheduleDatabase.getDatabase(context).scheduleDao())
                INSTANCE = instance
                instance
            }
        }
    }
    fun getAllPendingSchedule() = dao.getAllScheduleOfState(ScheduleState.PENDING.value)
    fun getAllFinishedSchedule() = dao.getAllScheduleExceptState(ScheduleState.PENDING.value)

    suspend fun getStateOfSchedule(id: Long) : ScheduleState =
        ScheduleState.fromInt(dao.getStateOfSchedule(id))
    suspend fun insert(schedule: Schedule) : Long = dao.insert(schedule)
    suspend fun updateScheduleState(id: Long, state: ScheduleState) = dao.updateState(id, state.value)
    suspend fun update(schedule: Schedule) = dao.update(schedule)
    suspend fun delete(schedule: Schedule) = dao.delete(schedule)

    fun getSearchResultOnFinishedSchedules(query: String) =
        dao.searchOnFinishedSchedules(query, ScheduleState.PENDING.value)
}