package com.mahmutalperenunal.adaptivehz.core.system

import android.app.Application
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE, application = Application::class)
class RefreshRateStatusTest {

    @Test
    fun `display rate is read without an activity`() {
        val status = RefreshRateController.readStatus(RuntimeEnvironment.getApplication())
        assertTrue("displayHz=${status.displayHz}", status.displayHz > 0f)
    }
}
