package com.subscriptionmanager.domain.model

import org.junit.Test
import org.junit.Assert.assertEquals

class BillingCycleTest {

    @Test
    fun `cyclesPerYear returns correct values`() {
        assertEquals(365.0, BillingCycle.DAILY.cyclesPerYear(), 0.01)
        assertEquals(52.0, BillingCycle.WEEKLY.cyclesPerYear(), 0.01)
        assertEquals(12.0, BillingCycle.MONTHLY.cyclesPerYear(), 0.01)
        assertEquals(1.0, BillingCycle.YEARLY.cyclesPerYear(), 0.01)
    }

    @Test
    fun `cyclesPerMonth returns correct values`() {
        assertEquals(30.0, BillingCycle.DAILY.cyclesPerMonth(), 0.01)
        assertEquals(4.33, BillingCycle.WEEKLY.cyclesPerMonth(), 0.01)
        assertEquals(1.0, BillingCycle.MONTHLY.cyclesPerMonth(), 0.01)
        assertEquals(1.0 / 12.0, BillingCycle.YEARLY.cyclesPerMonth(), 0.01)
    }
}