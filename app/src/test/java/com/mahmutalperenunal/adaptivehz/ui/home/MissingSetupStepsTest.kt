package com.mahmutalperenunal.adaptivehz.ui.home

import com.mahmutalperenunal.adaptivehz.ui.home.components.MissingSetupStep.ACCESSIBILITY
import com.mahmutalperenunal.adaptivehz.ui.home.components.MissingSetupStep.PERMISSION
import com.mahmutalperenunal.adaptivehz.ui.home.components.MissingSetupStep.SHIZUKU
import com.mahmutalperenunal.adaptivehz.ui.home.components.missingSetupSteps
import com.mahmutalperenunal.adaptivehz.ui.home.components.onlyLowRate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MissingSetupStepsTest {

    @Test
    fun `names only the steps that keep the setup from finishing`() {
        assertEquals(listOf(PERMISSION), missingSetupSteps(true, false, false, true))
        assertEquals(listOf(ACCESSIBILITY, PERMISSION), missingSetupSteps(false, false, false, false))
        assertEquals(listOf(SHIZUKU), missingSetupSteps(true, true, true, false))
        assertEquals(emptyList<Any>(), missingSetupSteps(true, true, false, false))
    }

    @Test
    fun `warns only about a screen without a second rate`() {
        assertEquals(60, onlyLowRate(listOf(60)))
        assertNull(onlyLowRate(listOf(60, 120)))
        assertNull("Rates are not known yet", onlyLowRate(emptyList()))
        assertNull("Some Samsung phones hide 60 Hz", onlyLowRate(listOf(90)))
    }
}
