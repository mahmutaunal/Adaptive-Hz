package com.mahmutalperenunal.adaptivehz.core.engine

import android.content.ContentResolver
import android.provider.Settings
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.annotation.Resetter

/** In-memory `Settings.Secure` that keeps every write in order, including repeated values. */
@Implements(Settings.Secure::class)
class FakeSecureSettings {
    companion object {
        private val values = linkedMapOf<String, String?>()
        private val recorded = mutableListOf<Pair<String, String?>>()

        val writes: List<Pair<String, String?>>
            @Synchronized get() = recorded.toList()

        @Synchronized
        fun value(key: String): String? = values[key]

        private val unreadable = mutableSetOf<String>()

        /** Mimics Android refusing to expose a private key to apps. */
        @Synchronized
        fun makeUnreadable(key: String) {
            unreadable += key
        }

        private fun read(key: String): String? {
            if (key in unreadable) throw SecurityException("Settings key: <$key> is not readable.")
            return value(key)
        }

        @Synchronized
        fun clearWrites() = recorded.clear()

        /** Changes a value the way the system or the user would: not recorded as an app write. */
        @Synchronized
        fun changeFromOutside(key: String, value: Any) {
            values[key] = value.toString()
        }

        @Synchronized
        private fun record(key: String, value: String?): Boolean {
            values[key] = value
            recorded += key to value
            return true
        }

        @JvmStatic
        @Implementation
        fun putInt(resolver: ContentResolver?, name: String, value: Int): Boolean =
            record(name, value.toString())

        @JvmStatic
        @Implementation
        fun putFloat(resolver: ContentResolver?, name: String, value: Float): Boolean =
            record(name, value.toString())

        @JvmStatic
        @Implementation
        fun putString(resolver: ContentResolver?, name: String, value: String?): Boolean =
            record(name, value)

        @JvmStatic
        @Implementation
        fun getString(resolver: ContentResolver?, name: String): String? = read(name)

        /** Serves the framework's own reads, which use the per-user variant. */
        @JvmStatic
        @Implementation
        fun getStringForUser(resolver: ContentResolver?, name: String, userId: Int): String? =
            read(name)

        @JvmStatic
        @Implementation
        fun getInt(resolver: ContentResolver?, name: String): Int =
            read(name)?.toIntOrNull() ?: throw Settings.SettingNotFoundException(name)

        @JvmStatic
        @Implementation
        fun getInt(resolver: ContentResolver?, name: String, def: Int): Int =
            read(name)?.toIntOrNull() ?: def

        @JvmStatic
        @Resetter
        @Synchronized
        fun reset() {
            values.clear()
            recorded.clear()
            unreadable.clear()
        }
    }
}

/** Android rejects private `Settings.System` keys written by an app; reproduce that here. */
@Implements(Settings.System::class)
class RejectingSystemSettings {
    companion object {
        @JvmStatic
        @Implementation
        fun putFloat(resolver: ContentResolver?, name: String, value: Float): Boolean =
            throw IllegalArgumentException("You cannot keep your settings in the secure settings.")
    }
}
