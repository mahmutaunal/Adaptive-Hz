package com.mahmutalperenunal.adaptivehz.core.apps

import com.mahmutalperenunal.adaptivehz.core.engine.model.AppRefreshProfileMode

/**
 * Keeps the apps that match the search text and the profile filter.
 *
 * Works on the complete list, so counts and bulk changes cover every matching app.
 */
internal fun List<InstalledAppInfo>.matching(
    query: String,
    profileFilter: AppRefreshProfileMode?
): List<InstalledAppInfo> {
    val text = query.trim()
    return filter { app ->
        (profileFilter == null || app.profileMode == profileFilter) &&
            (app.label.contains(text, ignoreCase = true) ||
                app.packageName.contains(text, ignoreCase = true))
    }
}
