package com.mahmutalperenunal.adaptivehz.core.apps

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.mahmutalperenunal.adaptivehz.core.prefs.AdaptiveHzPrefs
import com.mahmutalperenunal.adaptivehz.core.engine.model.AppRefreshProfileMode

/**
 * Provides installed app data used by dashboard and per-app profile screens.
 */

class InstalledAppsRepository(
    context: Context
) {
    private val appContext = context.applicationContext

    private val pm = appContext.packageManager

    private val recentAppsProvider = RecentAppsProvider(appContext)

    /**
     * Returns the full installed app list.
     */
    fun getInstalledApps(
        includeSystemApps: Boolean = false
    ): List<InstalledAppInfo> {
        return pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .asSequence()
            .filter { it.packageName != appContext.packageName }
            .mapNotNull { app ->
                runCatching {
                    val isSystem = (app.flags and ApplicationInfo.FLAG_SYSTEM) != 0

                    if (!includeSystemApps && isSystem) return@mapNotNull null

                    InstalledAppInfo(
                        packageName = app.packageName,
                        label = pm.getApplicationLabel(app).toString(),
                        profileMode = AdaptiveHzPrefs.getAppRefreshProfileMode(
                            context = appContext,
                            packageName = app.packageName
                        ),
                        lastUpdatedTime = runCatching {
                            pm.getPackageInfo(app.packageName, 0).lastUpdateTime
                        }.getOrDefault(0L),
                        isSystemApp = isSystem
                    )
                }.getOrNull()
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    /**
     * Prioritizes recent apps before falling back to configured profiles.
     */
    fun getDashboardApps(limit: Int = 5): List<InstalledAppInfo> {
        val recentApps = recentAppsProvider.getRecentApps(limit = limit)

        if (recentApps.isNotEmpty()) {
            return recentApps
        }

        val apps = getInstalledApps(includeSystemApps = false)

        val configuredApps = apps
            .filter { it.profileMode != AppRefreshProfileMode.DEFAULT }
            .sortedBy { it.label.lowercase() }

        return if (configuredApps.isNotEmpty()) {
            configuredApps.take(limit)
        } else {
            apps.sortedByDescending { it.lastUpdatedTime }.take(limit)
        }
    }
}
