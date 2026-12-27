package com.mahmutalperenunal.adaptivehz.ui.home

import com.mahmutalperenunal.adaptivehz.ui.home.components.MissingSetupStep.ACCESSIBILITY
import com.mahmutalperenunal.adaptivehz.ui.home.components.MissingSetupStep.PERMISSION
import com.mahmutalperenunal.adaptivehz.ui.home.components.MissingSetupStep.SHIZUKU
import com.mahmutalperenunal.adaptivehz.ui.home.components.missingSetupSteps
import org.junit.Assert.assertEquals
import org.junit.Test

class MissingSetupStepsTest {

    @Test
    fun `names only the steps that keep the setup from finishing`() {
        assertEquals(listOf(PERMISSION), missingSetupSteps(true, false, false, true))
        assertEquals(listOf(ACCESSIBILITY, PERMISSION), missingSetupSteps(false, false, false, false))
        assertEquals(listOf(SHIZUKU), missingSetupSteps(true, true, true, false))
        assertEquals(emptyList<Any>(), missingSetupSteps(true, true, false, false))
    }
}
