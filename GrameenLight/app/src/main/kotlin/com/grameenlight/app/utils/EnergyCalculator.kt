package com.grameenlight.app.utils

import com.grameenlight.app.model.Pole
import com.grameenlight.app.model.PoleStatus
import com.grameenlight.app.model.RepairStatus

/**
 * Calculates energy savings metrics from pole data.
 */
object EnergyCalculator {

    private const val WATTS_PER_BULB = 100.0          // Average streetlight wattage
    private const val DAYTIME_HOURS = 12.0             // Hours saved per fixed daytime-burning pole
    private const val DAYS_PER_MONTH = 30.0
    private const val COST_PER_KWH_INR = 8.0          // ₹8 per kWh (approx India rate)

    /**
     * Number of poles burning wastefully during daytime.
     */
    fun burningInDayCount(poles: List<Pole>): Int =
        poles.count { it.status == PoleStatus.BURNING_DAY }

    /**
     * Number of fixed poles (repairStatus = FIXED).
     */
    fun fixedCount(poles: List<Pole>): Int =
        poles.count { it.repairStatus == RepairStatus.FIXED }

    /**
     * Estimated monthly kWh saved from fixed daytime-burning poles.
     */
    fun monthlySavingsKwh(poles: List<Pole>): Double {
        val fixedDayBurning = poles.count {
            it.repairStatus == RepairStatus.FIXED && it.status != PoleStatus.BURNING_DAY
        }
        return fixedDayBurning * (WATTS_PER_BULB / 1000.0) * DAYTIME_HOURS * DAYS_PER_MONTH
    }

    /**
     * Estimated monthly savings in INR (₹).
     */
    fun monthlySavingsInr(poles: List<Pole>): Double =
        monthlySavingsKwh(poles) * COST_PER_KWH_INR

    /**
     * Overall efficiency score (0..100) — lower fused/burning = higher score.
     */
    fun efficiencyScore(poles: List<Pole>): Int {
        if (poles.isEmpty()) return 100
        val bad = poles.count { it.status != PoleStatus.WORKING }
        return ((1.0 - bad.toDouble() / poles.size) * 100).toInt()
    }
}
