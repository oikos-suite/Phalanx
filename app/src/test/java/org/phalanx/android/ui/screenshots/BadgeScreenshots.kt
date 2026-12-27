package org.phalanx.android.ui.screenshots

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.phalanx.android.data.model.Bridge
import org.phalanx.android.ui.components.InitialAvatar
import org.phalanx.android.ui.screens.roomlist.NetworkBadges
import org.phalanx.android.ui.screens.roomlist.label
import org.phalanx.android.ui.theme.page
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Every network's badge at the foot of a list avatar, as the rows show them, to compare them side by side. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, qualifiers = PHONE)
class BadgeScreenshots {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun badges() = compose.shoot("24_badges_reseaux") { Sheet() }

    @Test
    fun badgesLight() = compose.shoot("24_badges_reseaux_clair", dark = false) { Sheet() }

    @Composable
    private fun Sheet() {
        val cells = Bridge.entries.map { listOf(it) } + listOf(listOf(Bridge.WhatsApp, Bridge.Signal, Bridge.Telegram))
        Column(
            Modifier.statusBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            cells.chunked(COLUMNS).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) { row.forEach { Cell(it) } }
            }
        }
    }

    @Composable
    private fun Cell(networks: List<Bridge>) {
        val name = networks.map { stringResource(it.label) }.joinToString(" + ")
        Column(Modifier.width(78.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box {
                InitialAvatar(name = name, size = 52.dp, textStyle = MaterialTheme.typography.titleMedium)
                NetworkBadges(
                    networks,
                    ring = MaterialTheme.colorScheme.page,
                    modifier = Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 4.dp)
                )
            }
            Text(
                name,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }

    private companion object {
        const val COLUMNS = 4
    }
}
