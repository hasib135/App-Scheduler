package com.example.appscheduler.model

import com.example.appscheduler.util.ScheduleStateConverter
import org.junit.Before
import org.junit.Test

class ScheduleStateConverterTest {

    private lateinit var converter: ScheduleStateConverter

    @Before
    fun setUp() {
        converter = ScheduleStateConverter()
    }

    @Test
    fun `fromScheduleState should return correct integer value`() {
        assert(ScheduleState.PENDING.value == converter.fromScheduleState(ScheduleState.PENDING))
        assert(ScheduleState.SUCCESSFUL.value == converter.fromScheduleState(ScheduleState.SUCCESSFUL))
        assert(ScheduleState.FAILED.value == converter.fromScheduleState(ScheduleState.FAILED))
    }

    @Test
    fun `toScheduleState should return correct enum for valid values`() {
        assert(ScheduleState.PENDING == converter.toScheduleState(ScheduleState.PENDING.value))
        assert(ScheduleState.SUCCESSFUL == converter.toScheduleState(ScheduleState.SUCCESSFUL.value))
        assert(ScheduleState.FAILED == converter.toScheduleState(ScheduleState.FAILED.value))
    }
}