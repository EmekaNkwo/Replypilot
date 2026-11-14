package com.replypilot.core.handoff

import android.content.Intent
import android.net.Uri

/** Builds the "compose email" intent: recipient, subject and body filled in, ready for the user to tap Send. */
object EmailIntents {
    const val GMAIL = "com.google.android.gm"

    /**
     * Gmail ignores EXTRA_SUBJECT/EXTRA_TEXT on ACTION_SENDTO (checked on device), so subject and body go in the
     * mailto query too; the extras stay for mail apps that read those instead.
     * [packageName] pins a mail app (Gmail first); null lets any app that handles mailto: open it.
     */
    fun compose(address: String, subject: String?, body: String, packageName: String?): Intent =
        Intent(Intent.ACTION_SENDTO, Uri.parse(mailto(address, subject, body))).apply {
            putExtra(Intent.EXTRA_EMAIL, arrayOf(address))
            subject?.takeIf { it.isNotBlank() }?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
            putExtra(Intent.EXTRA_TEXT, body)
            packageName?.let(::setPackage)
        }

    /** `mailto:` with percent-encoded fields (spaces as %20, never "+", which Gmail would show literally). */
    fun mailto(address: String, subject: String?, body: String): String {
        val query = listOfNotNull(
            subject?.takeIf { it.isNotBlank() }?.let { "subject=${Uri.encode(it)}" },
            body.takeIf { it.isNotEmpty() }?.let { "body=${Uri.encode(it)}" },
        )
        return "mailto:${Uri.encode(address, "@")}" + if (query.isEmpty()) "" else query.joinToString("&", prefix = "?")
    }
}
