package com.mahmutalperenunal.adaptivehz.ui.support

import android.app.Application
import android.content.Intent
import com.mahmutalperenunal.adaptivehz.core.support.SupportDraft
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], manifest = Config.NONE, application = Application::class)
class MailIntentTest {

    @Test
    fun `special characters survive the link`() {
        val draft = SupportDraft("a@example.com", "Hız & 60%? [RATES]", "Satır 1\nçğıöşü = a+b #1")

        val intent = mailIntent(draft)

        assertEquals(Intent.ACTION_SENDTO, intent.action)
        assertEquals("mailto", intent.data!!.scheme)
        val query = intent.data!!.encodedSchemeSpecificPart.substringAfter('?').split('&')
            .associate { it.substringBefore('=') to android.net.Uri.decode(it.substringAfter('=')) }
        assertEquals(draft.subject, query["subject"])
        assertEquals(draft.body.replace("\n", "\r\n"), query["body"])
        assertEquals(draft.body, intent.getStringExtra(Intent.EXTRA_TEXT))
    }
}
