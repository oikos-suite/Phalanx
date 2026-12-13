package org.phalanx.android.ui.screenshots

import org.phalanx.android.data.model.Bridge
import org.phalanx.android.data.model.MessageBody
import org.phalanx.android.data.model.RoomSummary
import org.phalanx.android.ui.screens.roomlist.PeekLine
import org.phalanx.android.ui.screens.roomlist.RoomSource
import org.phalanx.android.ui.screens.roomlist.SourceCount

/** The chats every screenshot shows: the ones in the design canvas, so the two compare directly. */
internal object SampleRooms {
    private const val MINUTE = 60_000L
    private val now = System.currentTimeMillis()

    fun text(body: String) = MessageBody.Text(body, null, MessageBody.TextStyle.Normal)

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
        preview = text(preview),
        previewIsOwn = own,
        previewSender = sender,
        lastActivityMillis = now - minutesAgo * MINUTE,
        unreadCount = unread,
        highlightCount = 0,
        isFavourite = favourite,
        isEncrypted = true
    )

    val rooms = listOf(
        room("!maman", "Maman", "Les tomates ont poussé", 2, unread = 1, direct = true, favourite = true)
            .copy(bridge = Bridge.Signal),
        room("!lyon", "Weekend à Lyon", "On réserve le bouchon ?", 5, unread = 2, sender = "Tom", favourite = true)
            .copy(bridge = Bridge.WhatsApp),
        room("!grimpe", "Grimpe du jeudi", "Je ramène la corde neuve", 94, unread = 4, sender = "Inès")
            .copy(isFavourite = true),
        room("!lecture", "Club de lecture", "Pas de spoil, chapitre 9", 220, own = true),
        room("!tom", "Tom Rivière", "Rang F, pile au milieu", 1_500, direct = true, own = true, favourite = true)
            .copy(bridge = Bridge.WhatsApp),
        room("!agence", "Agence Dupont", "Les clés sont chez la gardienne", 4_400, direct = true)
            .copy(bridge = Bridge.Signal),
        room("!lea", "Léa Dubois", "Trouvé un appart à la Croix-Rousse", 5_800, direct = true, favourite = true)
    )

    val sources = listOf(
        SourceCount(RoomSource.All, rooms.size, unread = 7),
        SourceCount(RoomSource.Network(Bridge.WhatsApp), 2, unread = 2),
        SourceCount(RoomSource.Network(Bridge.Signal), 2, unread = 1),
        SourceCount(RoomSource.Matrix, 3, unread = 4)
    )

    val peek = listOf(
        PeekLine("Inès", text("Je ramène la corde neuve")),
        PeekLine("Malo", text("Qui a les dégaines ?")),
        PeekLine("Inès", text("Rendez-vous 19 h au mur"))
    )
}
