package com.replypilot.integrations.email

import com.replypilot.core.handoff.EmailIntents
import com.replypilot.domain.messaging.ChannelAdapter
import com.replypilot.domain.messaging.OutboundMessage
import com.replypilot.domain.messaging.SendOutcome
import com.replypilot.domain.model.AvailabilityState
import com.replypilot.domain.model.ChannelCapability
import com.replypilot.domain.model.ChannelDescriptor
import com.replypilot.domain.model.ChannelId
import com.replypilot.domain.model.ChannelStatus
import com.replypilot.domain.model.IntegrationMode
import com.replypilot.domain.model.ManualHandoff
import javax.inject.Inject
import javax.inject.Singleton

/** Email is manual-only: at the scheduled time ReplyPilot opens Gmail (or your mail app) with recipient, subject and body filled in. */
@Singleton
class EmailAdapter @Inject constructor() : ChannelAdapter {
    override val descriptor = ChannelDescriptor(
        id = ChannelId.EMAIL,
        mode = IntegrationMode.MANUAL_HANDOFF,
        capabilities = setOf(ChannelCapability.MANUAL_HANDOFF, ChannelCapability.ATTACHMENTS),
        limitations = listOf(
            "Manual only: ReplyPilot opens Gmail with the recipient, subject and message filled in; you press Send.",
            "Incoming email isn't read, so auto-replies aren't available.",
        ),
    )

    override suspend fun status() = ChannelStatus(descriptor, AvailabilityState.MANUAL_ONLY, "Opens Gmail with the email ready to send")

    override suspend fun send(message: OutboundMessage) =
        SendOutcome.NeedsManualAction("Email is sent from Gmail. Tap to open it with the recipient, subject and message filled in.", handoffFor(message))

    override fun handoffFor(message: OutboundMessage): ManualHandoff {
        val address = message.recipient.address.trim()
        val subject = message.subject?.trim()?.takeIf { it.isNotEmpty() }
            ?: message.body.lineSequence().firstOrNull().orEmpty().trim().take(SUBJECT_CHARS)
        if (message.attachments.isNotEmpty()) {
            return ManualHandoff(
                ManualHandoff.Kind.SHARE_FILES, message.body, attachments = message.attachments, recipientAddress = address, subject = subject,
            )
        }
        // The mailto uri is a fallback for mail apps that ignore the compose extras.
        val uri = EmailIntents.mailto(address, subject, message.body)
        return ManualHandoff(ManualHandoff.Kind.COMPOSE_EMAIL, message.body, uri, recipientAddress = address, subject = subject)
    }

    private companion object {
        const val SUBJECT_CHARS = 78
    }
}
