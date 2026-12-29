package com.mahmutalperenunal.adaptivehz.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mahmutalperenunal.adaptivehz.R
import com.mahmutalperenunal.adaptivehz.core.shizuku.ShizukuAccessState
import com.mahmutalperenunal.adaptivehz.core.shizuku.ShizukuGrantResult
import com.mahmutalperenunal.adaptivehz.ui.home.components.SetupComponent
import com.mahmutalperenunal.adaptivehz.ui.theme.AdaptiveHzTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SetupShizukuGrantInstrumentedTest {

    @get:Rule
    val compose = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private var shizuku by mutableStateOf(ShizukuAccessState.NOT_RUNNING)
    private var granted by mutableStateOf(false)
    private var granting by mutableStateOf(false)
    private var problem by mutableStateOf<ShizukuGrantResult?>(null)
    private var clicks = 0

    @Test
    fun offersTheGrantOnlyWhileShizukuIsReadyAndThePermissionIsMissing() {
        showSetup()
        text(R.string.setup_shizuku_grant_button).assertDoesNotExist()
        text(R.string.setup_no_computer_hint).performScrollTo().assertIsDisplayed()

        shizuku = ShizukuAccessState.READY
        text(R.string.setup_shizuku_grant_button).performScrollTo().performClick()
        assertEquals(1, clicks)

        granting = true
        text(R.string.setup_shizuku_granting).assertIsNotEnabled()

        granting = false
        problem = ShizukuGrantResult.BLOCKED
        text(R.string.setup_shizuku_grant_blocked_xiaomi).performScrollTo().assertIsDisplayed()

        granted = true
        text(R.string.setup_shizuku_grant_button).assertDoesNotExist()
        text(R.string.setup_shizuku_grant_blocked_xiaomi).assertDoesNotExist()
    }

    private fun text(id: Int) = compose.onNodeWithText(context.getString(id))

    private fun showSetup() = compose.setContent {
        AdaptiveHzTheme {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                SetupComponent(
                    accessibilityEnabled = true,
                    adbGranted = granted,
                    batteryOptimizationsIgnored = true,
                    notificationsGranted = true,
                    usageAccessGranted = true,
                    shizukuAccessState = shizuku,
                    shizukuRequired = false,
                    keepAliveEnabled = true,
                    isXiaomiDevice = true,
                    supportedRates = listOf(60, 120),
                    labelOn = "",
                    labelOff = "",
                    labelGranted = "",
                    labelRequired = "",
                    toastStabilityEnabled = "",
                    toastStabilityDisabled = "",
                    toastOpenNotificationSettingsFailed = "",
                    rootAvailable = false,
                    grantingWithShizuku = granting,
                    shizukuGrantProblem = problem,
                    onOpenAccessibilitySettings = {},
                    onVerifyAdb = {},
                    onGrantWithRoot = {},
                    onGrantWithShizuku = { clicks++ },
                    onOpenAppInfo = {},
                    onRequestIgnoreBatteryOptimizations = {},
                    onRequestNotificationPermission = {},
                    onOpenUsageAccessSettings = {},
                    onRequestShizukuPermission = {},
                    onSetKeepAliveEnabled = {}
                )
            }
        }
    }
}
