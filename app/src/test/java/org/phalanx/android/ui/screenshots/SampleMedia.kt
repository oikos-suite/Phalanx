package org.phalanx.android.ui.screenshots

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.annotation.DelicateCoilApi
import coil3.asImage
import coil3.decode.DataSource
import coil3.intercept.Interceptor
import coil3.request.ImageResult
import coil3.request.SuccessResult
import kotlinx.coroutines.flow.MutableStateFlow
import org.phalanx.android.data.model.MediaRef
import org.phalanx.android.data.model.MediaRequest
import org.phalanx.android.data.model.Member
import org.phalanx.android.data.model.MemberRole
import org.phalanx.android.data.model.MessageBody
import org.phalanx.android.data.model.Participant
import org.phalanx.android.data.model.TimelineEntry
import org.phalanx.android.data.repository.RoomGallery
import org.phalanx.android.data.repository.RoomGalleryRepository

/** What "Weekend à Lyon" has shared: photos, a video, files, pinned messages and its members. */
internal object SampleMedia {
    private const val DAY = 24 * 60 * 60_000L

    fun photo(index: Int) = MessageBody.Image(
        media = MediaRef("photo-$index"),
        thumbnail = null,
        width = 1600,
        height = 1200,
        caption = null,
        isSticker = false,
        filename = "IMG_20261213_18${index}2.jpg",
        mimeType = "image/jpeg",
        sizeBytes = 2_840_000L + index
    )

    private val video = MessageBody.Video(
        media = MediaRef("photo-7"),
        thumbnail = MediaRef("photo-7"),
        width = 1920,
        height = 1080,
        durationMillis = 12_000L,
        filename = "traboules.mp4",
        mimeType = "video/mp4",
        caption = null
    )

    val billets = file("Billets TGV Lyon.pdf", "application/pdf", 184_000L)

    fun file(name: String, mime: String, bytes: Long) = MessageBody.File(MediaRef(name), name, mime, bytes, null)

    private fun shared(id: String, body: MessageBody, daysAgo: Int, sender: String = "Inès") = SampleChat.photo.copy(
        id = id,
        eventId = "\$$id",
        senderName = sender,
        body = body,
        timestampMillis = SampleChat.photo.timestampMillis - daysAgo * DAY
    )

    private val photos = List(7) { shared("p$it", photo(it), it) } + shared("v1", video, 8, "Tom")
    private val files = listOf(
        shared("f1", billets, 1, "Inès"),
        shared("f2", file("Liste des visites.xlsx", "application/vnd.ms-excel", 42_000L), 3, "Tom"),
        shared("f3", file("Plan du Vieux Lyon.png", "image/png", 3_100_000L), 9, "Tom")
    )
    private val messages = SampleChat.entries.filterIsInstance<TimelineEntry.Message>()

    private val members = listOf(
        Participant(Member("@k:exemple.org", "K", null), MemberRole.Admin, invited = false),
        Participant(Member("@ines:exemple.org", "Inès", null), MemberRole.Moderator, invited = false),
        Participant(Member("@tom:exemple.org", "Tom", null), MemberRole.Member, invited = false),
        Participant(Member("@malo:exemple.org", "Malo", null), MemberRole.Member, invited = true)
    )

    val gallery: RoomGalleryRepository = Galleries(Gallery(messages.filter { it.id == "m5" }, photos + files, members))

    /** A conversation where nothing was ever pinned or shared. */
    val empty: RoomGalleryRepository = Galleries(Gallery(emptyList(), emptyList(), members.take(2)))

    private class Galleries(private val gallery: RoomGallery) : RoomGalleryRepository {
        override suspend fun open(roomId: String) = Result.success(gallery)

        override fun current(roomId: String) = gallery
    }

    private class Gallery(
        pinned: List<TimelineEntry.Message>,
        media: List<TimelineEntry.Message>,
        private val members: List<Participant>
    ) : RoomGallery {
        override val pinned = MutableStateFlow(pinned)
        override val media = MutableStateFlow(media)
        override val hasMoreMedia = MutableStateFlow(false)

        override suspend fun loadMoreMedia() = false

        override suspend fun members() = members
    }

    /** Draws a landscape for every picture asked for, each reference its own hour of the day. */
    @OptIn(DelicateCoilApi::class)
    fun drawPictures(context: Context) {
        val drawn = object : Interceptor {
            override suspend fun intercept(chain: Interceptor.Chain): ImageResult {
                val ref = (chain.request.data as? MediaRequest)?.ref?.serialized.orEmpty()
                return SuccessResult(landscape(ref).asImage(), chain.request, DataSource.MEMORY)
            }
        }
        SingletonImageLoader.setUnsafe(ImageLoader.Builder(context).components { add(drawn) }.build())
    }

    fun landscape(seed: String): Bitmap {
        val bitmap = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val hue = (seed.hashCode() and 0xFF) * 360f / 256f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val sky = intArrayOf(Color.HSVToColor(floatArrayOf(hue, 0.55f, 0.55f)), tone(hue + 40f, 0.35f, 0.95f))
        paint.shader = LinearGradient(0f, 0f, 0f, HEIGHT * 0.7f, sky, null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(), paint)
        paint.shader = null
        paint.color = tone(hue + 60f, 0.15f, 1f)
        canvas.drawCircle(WIDTH * 0.7f, HEIGHT * 0.42f, HEIGHT * 0.09f, paint)
        paint.color = tone(hue + 10f, 0.5f, 0.45f)
        canvas.drawOval(-WIDTH * 0.3f, HEIGHT * 0.55f, WIDTH * 0.8f, HEIGHT * 1.6f, paint)
        paint.color = tone(hue - 10f, 0.6f, 0.3f)
        canvas.drawOval(WIDTH * 0.25f, HEIGHT * 0.68f, WIDTH * 1.4f, HEIGHT * 1.7f, paint)
        return bitmap
    }

    private fun tone(hue: Float, saturation: Float, value: Float) =
        Color.HSVToColor(floatArrayOf((hue + 360f) % 360f, saturation, value))

    private const val WIDTH = 800
    private const val HEIGHT = 600
}
