package com.example.appscheduler.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize

@Parcelize
@Entity(tableName = "schedules")
data class Schedule(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val appName: String,
    val packageName: String,
    val icon: ByteArray?,
    val scheduledTimeInMillis: Long,
    val state: ScheduleState
) : Parcelable {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Schedule

        if (id != other.id) return false
        if (scheduledTimeInMillis != other.scheduledTimeInMillis) return false
        if (title != other.title) return false
        if (appName != other.appName) return false
        if (packageName != other.packageName) return false
        if (icon != null) {
            if (other.icon == null) return false
            if (!icon.contentEquals(other.icon)) return false
        } else if (other.icon != null) return false
        if (state != other.state) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + scheduledTimeInMillis.hashCode()
        result = 31 * result + title.hashCode()
        result = 31 * result + appName.hashCode()
        result = 31 * result + packageName.hashCode()
        result = 31 * result + (icon?.contentHashCode() ?: 0)
        result = 31 * result + state.hashCode()
        return result.toInt()
    }
}
