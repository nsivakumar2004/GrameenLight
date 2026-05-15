package com.grameenlight.app

import com.grameenlight.app.model.PoleStatus
import com.grameenlight.app.utils.EnergyCalculator
import com.grameenlight.app.utils.SampleData
import org.junit.Assert.*
import org.junit.Test

class EnergyCalculatorTest {
    @Test
    fun `efficiency score 100 for empty list`() {
        assertEquals(100, EnergyCalculator.efficiencyScore(emptyList()))
    }

    @Test
    fun `burning day count is accurate`() {
        val poles = SampleData.samplePoles
        val expected = poles.count { it.status == PoleStatus.BURNING_DAY }
        assertEquals(expected, EnergyCalculator.burningInDayCount(poles))
    }

    @Test
    fun `monthly savings non-negative`() {
        assertTrue(EnergyCalculator.monthlySavingsInr(SampleData.samplePoles) >= 0)
    }
}
