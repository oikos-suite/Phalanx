package org.phalanx.android.ui.screenshots

import org.phalanx.android.data.model.Bridge
import org.phalanx.android.data.model.ReactionSummary
import org.phalanx.android.data.model.ReplyPreview
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.data.model.SendState
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.ui.screens.roomlist.RoomSource
import org.phalanx.android.ui.screens.roomlist.SourceCount

/** The made-up chats of the README's images, in English like the README. Nobody real is in them. */
internal object ReadmeSamples {
    private const val MINUTE = 60_000L
    private val now = System.currentTimeMillis()

    private fun room(
        id: String,
        name: String,
        preview: String,
        minutesAgo: Long,
        unread: Long = 0,
        direct: Boolean = false,
        sender: String? = null,
        own: Boolean = false,
        favourite: Boolean = false
    ) = RoomSummary(
        id = id,
        name = name,
        isDirect = direct,
        avatar = null,
        preview = SampleRooms.text(preview),
        previewIsOwn = own,
        previewSender = sender,
        lastActivityMillis = now - minutesAgo * MINUTE,
        unreadCount = unread,
        highlightCount = 0,
        isFavourite = favourite,
        isEncrypted = true
    )

    val rooms = listOf(
        room("!mum", "Mum", "The tomatoes are finally red", 2, unread = 1, direct = true, favourite = true)
            .copy(bridge = Bridge.Signal),
        room("!lyon", "Weekend in Lyon", "Shall we book the bouchon?", 5, unread = 2, sender = "Tom", favourite = true)
            .copy(bridge = Bridge.WhatsApp, memberCount = 4L),
        room("!climb", "Thursday climbing", "I'm bringing the new rope", 94, unread = 4, sender = "Inès")
            .copy(isFavourite = true),
        room("!books", "Book club", "No spoilers, I'm on chapter 9", 220, own = true),
        room("!tom", "Tom Rivière", "Row F, right in the middle", 1_500, direct = true, own = true, favourite = true)
            .copy(bridge = Bridge.WhatsApp),
        room("!agency", "Dupont lettings", "The keys are with the caretaker", 4_400, direct = true)
            .copy(bridge = Bridge.Signal),
        room("!lea", "Léa Dubois", "Found a flat in Croix-Rousse", 5_800, direct = true, favourite = true)
    )

    val sources = listOf(
        SourceCount(RoomSource.All, rooms.size, unread = 7),
        SourceCount(RoomSource.Network(Bridge.WhatsApp), 2, unread = 2),
        SourceCount(RoomSource.Network(Bridge.Signal), 2, unread = 1),
        SourceCount(RoomSource.Matrix, 3, unread = 4)
    )

    val lyon = rooms[1]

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
        senderId = if (own) "@camille:example.org" else "@${sender.lowercase()}:example.org",
        senderName = if (own) "Camille" else sender,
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

    private fun reacted(key: String, count: Int, byMe: Boolean) =
        ReactionSummary(key, count, byMe, senderIds = List(count) { "@$it:example.org" })

    /** The message the long-press menu is open on. */
    val plan = message(
        "m7",
        "Camille",
        "Fourvière at sunset, then a bouchon for dinner on Saturday?",
        14,
        own = true,
        reactions = listOf(reacted("🔥", 2, byMe = false))
    )

    /** The "Weekend in Lyon" conversation, newest message first. */
    val chat: List<TimelineEntry> = listOf(
        message(
            "m9",
            "Tom",
            "Shall we book the bouchon?",
            5,
            replyTo = ReplyPreview("Inès", SampleRooms.text("Where do we eat on Saturday night?"), eventId = "\$m6")
        ),
        message("m8", "Inès", "I'll get the train tickets tomorrow morning", 9),
        plan,
        message("m6", "Inès", "Where do we eat on Saturday night?", 16),
        message("m5", "Tom", "Vieux Lyon in the morning, then Fourvière", 31),
        message("m4", "Tom", "I made a list of places to see", 32),
        message("m3", "Camille", "Amazing! I'll sort out the flat", 58, own = true),
        message(
            "m2",
            "Inès",
            "Is the weekend of the 20th still on?",
            61,
            reactions = listOf(reacted("👍", 3, byMe = true))
        ),
        TimelineEntry.DayDivider("d1", now - 61 * MINUTE)
    )
}
