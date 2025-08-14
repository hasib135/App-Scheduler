package com.example.appscheduler.model

import androidx.annotation.VisibleForTesting
import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedules WHERE state = :state ORDER BY scheduledTimeInMillis ASC")
    fun getAllScheduleOfState(state: Int): LiveData<List<Schedule>>

    @Query("SELECT * FROM schedules WHERE state != :state ORDER BY scheduledTimeInMillis DESC")
    fun getAllScheduleExceptState(state: Int): LiveData<List<Schedule>>

    @Query("SELECT state FROM schedules WHERE id = :id")
    suspend fun getStateOfSchedule(id: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(schedule: Schedule): Long

    @Query("UPDATE schedules SET state = :state WHERE id = :id")
    suspend fun updateState(id: Long, state: Int)

    @Update
    suspend fun update(schedule: Schedule)

    @Delete
    suspend fun delete(schedule: Schedule) : Int

    @Query("""
    SELECT * FROM schedules
    WHERE state != :pendingState
      AND (
           title LIKE '%' || :query || '%'
        OR appName LIKE '%' || :query || '%'
        OR (CASE state
               WHEN 1 THEN 'SUCCESSFUL'
               WHEN 2 THEN 'FAILED'
            END) LIKE '%' || :query || '%'
      ) ORDER BY scheduledTimeInMillis DESC
""")
    fun searchOnFinishedSchedules(query: String, pendingState: Int): LiveData<List<Schedule>>

    // TODO: Include date and time in search
    /*@Query("""
    SELECT * FROM schedules
    WHERE state != :pendingState
    AND (
    title LIKE '%' || :query || '%'
    OR appName LIKE '%' || :query || '%'
    OR (CASE state
    WHEN 1 THEN 'SUCCESSFUL'
    WHEN 2 THEN 'FAILED'
    END) LIKE '%' || :query || '%'
    OR strftime('%Y-%m-%d %H:%M', scheduledTimeInMillis / 1000, 'unixepoch') 
    LIKE '%' || :query || '%'
    ) ORDER BY scheduledTimeInMillis DESC
    """)
    fun searchOnFinishedSchedules(query: String, pendingState: Int): LiveData<List<Schedule>>
*/
    @VisibleForTesting
    @Query("SELECT * FROM schedules WHERE id = :id")
    fun getScheduleById(id: Long) : Schedule
}