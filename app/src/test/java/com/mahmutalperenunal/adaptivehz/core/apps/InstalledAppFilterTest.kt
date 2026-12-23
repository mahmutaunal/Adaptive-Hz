package com.mahmutalperenunal.adaptivehz.core.apps

import com.mahmutalperenunal.adaptivehz.core.engine.model.AppRefreshProfileMode
import org.junit.Assert.assertEquals
import org.junit.Test

class InstalledAppFilterTest {

    private val apps = (1..60).map { app("App $it", "com.example.app$it") } +
        app("İş Bankası", "com.pozitron.iscep", AppRefreshProfileMode.FORCE_MIN) +
        app("Zeta", "org.zeta", AppRefreshProfileMode.FORCE_MAX)

    @Test
    fun `profile filter finds apps beyond the first twenty`() {
        assertEquals(listOf("org.zeta"), find(filter = AppRefreshProfileMode.FORCE_MAX))
        assertEquals(60, find(filter = AppRefreshProfileMode.DEFAULT).size)
    }

    @Test
    fun `no filter returns everything`() {
        assertEquals(apps.map { it.packageName }, find())
        assertEquals(62, find(query = "  ").size)
    }

    @Test
    fun `search matches label and package without case, including Turkish letters`() {
        assertEquals(listOf("com.pozitron.iscep"), find(query = "iş"))
        assertEquals(listOf("com.pozitron.iscep"), find(query = "POZITRON"))
        assertEquals(listOf("org.zeta"), find(query = " zeta "))
    }

    @Test
    fun `search and filter are combined`() {
        assertEquals(emptyList<String>(), find("zeta", AppRefreshProfileMode.FORCE_MIN))
    }

    private fun find(query: String = "", filter: AppRefreshProfileMode? = null) =
        apps.matching(query, filter).map { it.packageName }

    private fun app(
        label: String,
        packageName: String,
        mode: AppRefreshProfileMode = AppRefreshProfileMode.DEFAULT
    ) = InstalledAppInfo(
        packageName = packageName,
        label = label,
        profileMode = mode,
        lastUpdatedTime = 0L,
        isSystemApp = false
    )
}
