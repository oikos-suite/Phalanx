package org.phalanx.android.ui.screenshots

import org.phalanx.android.data.model.MediaRef
import org.phalanx.android.data.model.MessageBody
import org.phalanx.android.data.model.ReactionSummary
import org.phalanx.android.data.model.ReplyPreview
import org.phalanx.android.data.model.SendState
import org.phalanx.android.data.model.TimelineEntry

/** The "Weekend à Lyon" conversation of the design canvas, newest message first. */
internal object SampleChat {
    private const val MINUTE = 60_000L
    private val now = System.currentTimeMillis()

    private fun message(
        id: String,
        sender: String,
        body: String,
        minutesAgo: Long,
        own: Boolean = false,
        reactions: List<ReactionSummary> = emptyList(),
        replyTo: ReplyPreview? = null
    ) = TimelineEntry.Message(
        id = id,
        eventId = "\$$id",
        transactionId = null,
        senderId = if (own) "@k:exemple.org" else "@${sender.lowercase()}:exemple.org",
        senderName = if (own) "K" else sender,
        senderAvatar = null,
        isOwn = own,
        body = SampleRooms.text(body),
        replyTo = replyTo,
        reactions = reactions,
        timestampMillis = now - minutesAgo * MINUTE,
        isEdited = false,
        sendState = SendState.Sent,
        canReply = true,
        canEdit = own,
        isRead = own
    )

    /** The group the conversation is in, as the list shows it. */
    val room = SampleRooms.rooms[1].copy(memberCount = 4)

    /** What the user types in the conversation. */
    const val DRAFT = "On réserve pour 20 h ?"

    /** [DRAFT] as it leaves the field: a local echo, not yet sent. */
    val sending: TimelineEntry.Message = message("m10", "K", DRAFT, 0, own = true)
        .copy(eventId = null, transactionId = "t10", sendState = SendState.Sending, isRead = false)

    /** [DRAFT] once sent and read: the newest message, and the user's. */
    val read: TimelineEntry.Message =
        sending.copy(eventId = "\$m10", transactionId = null, sendState = SendState.Sent, isRead = true)

    /** A photo Inès just sent, still on its way to the phone. */
    val photo: TimelineEntry.Message = message("m11", "Inès", "", 1).copy(
        body = MessageBody.Image(
            media = MediaRef("mxc://exemple.org/fourviere"),
            thumbnail = null,
            width = 1200,
            height = 900,
            caption = null,
            isSticker = false,
            filename = "fourviere.jpg",
            mimeType = "image/jpeg",
            blurhash = "LEHV6nWB2yk8pyo0adR*.7kCMdnj"
        )
    )

    private fun cheers(count: Int, byMe: Boolean) =
        ReactionSummary("👍", count, byMe, senderIds = List(count) { "@$it:exemple.org" })

    val entries: List<TimelineEntry> = listOf(
        message(
            "m9",
            "Tom",
            "On réserve le bouchon ?",
            5,
            replyTo = ReplyPreview("Inès", SampleRooms.text("Samedi soir on mange où ?"), eventId = "\$m6")
        ),
        message("m8", "Inès", "Je prends les billets de train demain matin", 9),
        message("m7", "K", "Parfait, j'arrive vendredi", 14, own = true, reactions = listOf(cheers(2, byMe = false))),
        message("m6", "Inès", "Samedi soir on mange où ?", 16),
        message("m5", "Tom", "Le Vieux Lyon le matin, puis Fourvière", 31),
        message("m4", "Tom", "J'ai fait une liste de visites", 32),
        message("m3", "K", "Trop bien ! Je m'occupe de l'appart", 58, own = true),
        message("m2", "Inès", "Le weekend du 20, ça tient ?", 61, reactions = listOf(cheers(3, byMe = true))),
        TimelineEntry.DayDivider("d1", now - 61 * MINUTE)
    )
}
