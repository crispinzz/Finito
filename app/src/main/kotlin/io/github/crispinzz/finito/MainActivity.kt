package io.github.crispinzz.finito

import android.app.ActivityManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.crispinzz.finito.data.Language
import io.github.crispinzz.finito.data.Store
import io.github.crispinzz.finito.ui.home.Home
import io.github.crispinzz.finito.ui.home.LoosenGate
import io.github.crispinzz.finito.ui.home.SettingsScreen
import io.github.crispinzz.finito.ui.onboarding.AccessStep
import io.github.crispinzz.finito.ui.onboarding.Onboarding
import io.github.crispinzz.finito.ui.theme.Finito
import io.github.crispinzz.finito.ui.theme.FinitoTheme
import io.github.crispinzz.finito.ui.theme.Motion

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(base: Context) = super.attachBaseContext(Language.wrap(base))

    override fun onCreate(savedInstanceState: Bundle?) {
        // The app is always black, whatever the system theme is.
        enableEdgeToEdge(SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        // Some phones stop an app when its card is swiped away, and the block would stop with it. No card, no accident.
        getSystemService(ActivityManager::class.java).appTasks.forEach { it.setExcludeFromRecents(true) }
        setContent { FinitoTheme { App(Store.of(this)) } }
    }
}

private enum class Place { Questions, Home, Access, Settings }

@Composable
private fun App(store: Store) {
    var place by rememberSaveable { mutableStateOf(if (store.choices.onboarded) Place.Home else Place.Questions) }
    // A change that loosens a rule waits here until the dot has been held to the end.
    var waiting by remember { mutableStateOf<(() -> Unit)?>(null) }

    AnimatedContent(
        place to (waiting != null),
        transitionSpec = { fadeIn(Motion.settle(420)) togetherWith fadeOut(Motion.settle(140)) },
        label = "place",
    ) { (shown, gated) ->
        when {
            gated -> LoosenGate(onLoosen = { waiting?.invoke(); waiting = null }, onKeep = { waiting = null })
            shown == Place.Questions -> Onboarding(store) { place = Place.Home }
            shown == Place.Home -> Home(store, onSettings = { place = Place.Settings }, onAccess = { place = Place.Access }, onLoosen = { waiting = it })
            shown == Place.Access -> {
                BackHandler { place = Place.Home }
                Box(Modifier.fillMaxSize().background(Finito.colors.paper)) { AccessStep { place = Place.Home } }
            }
            // Answering again can loosen any rule, so it asks for the same patience.
            else -> SettingsScreen(store, onLoosen = { waiting = it }, onRestart = { waiting = { place = Place.Questions } },
                onErase = { waiting = { store.eraseEverything(); place = Place.Questions } }, onClose = { place = Place.Home })
        }
    }
}
