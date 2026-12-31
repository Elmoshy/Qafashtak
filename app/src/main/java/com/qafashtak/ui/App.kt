package com.qafashtak.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qafashtak.acting.ActingGame
import com.qafashtak.core.GameType
import com.qafashtak.letters.LettersGame
import com.qafashtak.qarebt.QarebtGame
import com.qafashtak.settings.Prefs
import com.qafashtak.spy.SpyGame
import com.qafashtak.update.UpdateManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface Screen {
    data object Home : Screen
    data object Dice : Screen
    data class Setup(val game: GameType) : Screen
    data class SpyConfig(val players: List<String>) : Screen
    data class SpyReveal(val g: SpyGame) : Screen
    data class SpyDiscuss(val g: SpyGame, val note: String) : Screen
    data class SpyVote(val g: SpyGame) : Screen
    data class SpyGuess(val g: SpyGame, val spy: Int) : Screen
    data class QConfig(val players: List<String>) : Screen
    data class QReveal(val g: QarebtGame) : Screen
    data class QPlay(val g: QarebtGame) : Screen
    data class ActingConfig(val players: List<String>) : Screen
    data class ActingPlay(val g: ActingGame) : Screen
    data class LettersConfig(val players: List<String>, val excludedJudge: Int? = null) : Screen
    data class LettersPlay(val g: LettersGame) : Screen
    data object Words : Screen
    data class Result(val title: String, val body: String, val replay: Screen?) : Screen
}

private const val DISMISSED_UPDATE = "dismissed_update"

@Composable
fun App() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }

    var update by remember { mutableStateOf<UpdateManager.Release?>(null) }
    var downloading by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val latest = withContext(Dispatchers.IO) {
            runCatching { UpdateManager.latest(context) }.getOrNull()
        }
        if (latest != null && Prefs.getString(DISMISSED_UPDATE, "") != latest.tag) update = latest
    }

    fun dismiss() {
        update?.let { Prefs.putString(DISMISSED_UPDATE, it.tag) }
        update = null
        error = null
    }

    BackHandler(screen !is Screen.Home) { screen = Screen.Home }

    Box(Modifier.fillMaxSize()) {
        when (val s = screen) {
            Screen.Home -> HomeScreen(
                { g -> screen = if (g == GameType.DICE) Screen.Dice else Screen.Setup(g) },
                { screen = Screen.Words }
            )
            Screen.Dice -> DiceScreen { screen = Screen.Home }
            Screen.Words -> WordsScreen { screen = Screen.Home }
            is Screen.Setup -> SetupScreen(s.game) { names ->
                screen = when (s.game) {
                    GameType.SPY -> Screen.SpyConfig(names)
                    GameType.QAREBT -> Screen.QConfig(names)
                    GameType.ACTING -> Screen.ActingConfig(names)
                    GameType.LETTERS -> Screen.LettersConfig(names)
                    GameType.DICE -> Screen.Dice
                }
            }
            is Screen.SpyConfig -> SpyConfigScreen(s.players) { screen = Screen.SpyReveal(it) }
            is Screen.SpyReveal -> SpyRevealScreen(s.g) { screen = Screen.SpyDiscuss(s.g, "") }
            is Screen.SpyDiscuss -> SpyDiscussScreen(s.g, s.note) { screen = Screen.SpyVote(s.g) }
            is Screen.SpyVote -> SpyVoteScreen(s.g) { screen = it }
            is Screen.SpyGuess -> SpyGuessScreen(s.g, s.spy) { screen = it }
            is Screen.QConfig -> QConfigScreen(s.players) { screen = Screen.QReveal(it) }
            is Screen.QReveal -> QRevealScreen(s.g) { screen = Screen.QPlay(s.g) }
            is Screen.QPlay -> QPlayScreen(s.g) { screen = it }
            is Screen.ActingConfig -> ActingConfigScreen(s.players) { screen = Screen.ActingPlay(it) }
            is Screen.ActingPlay -> ActingPlayScreen(s.g) { screen = it }
            is Screen.LettersConfig -> LettersConfigScreen(s.players, s.excludedJudge) { screen = Screen.LettersPlay(it) }
            is Screen.LettersPlay -> LettersPlayScreen(s.g) { screen = it }
            is Screen.Result -> ResultScreen(s, onHome = { screen = Screen.Home }, onReplay = { screen = it })
        }

        update?.let { available ->
            AlertDialog(
                onDismissRequest = { if (!downloading) dismiss() },
                title = { Text("تحديث جديد", color = Gold, fontWeight = FontWeight.Black) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("الإصدار ${available.versionName} نزل على GitHub.")
                        if (available.notes.isNotBlank()) {
                            Text(
                                available.notes.trim(),
                                fontSize = 13.sp,
                                color = Muted,
                                maxLines = 5,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (downloading) {
                            LinearProgressIndicator(
                                progress = { progress / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("جاري التحميل $progress%")
                        }
                        error?.let { Text(it, color = Red, fontSize = 13.sp) }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = !downloading,
                        onClick = {
                            error = null
                            downloading = true
                            progress = 0
                            scope.launch {
                                try {
                                    val apk = withContext(Dispatchers.IO) {
                                        UpdateManager.download(context, available) { progress = it }
                                    }
                                    downloading = false
                                    UpdateManager.install(context, apk)
                                } catch (e: Exception) {
                                    downloading = false
                                    error = "مش قادر أنزّل التحديث: ${e.message ?: "خطأ في الشبكة"}"
                                }
                            }
                        }
                    ) { Text(if (downloading) "بيتنزل..." else "تحديث الآن") }
                },
                dismissButton = {
                    TextButton(enabled = !downloading, onClick = { dismiss() }) { Text("لاحقًا") }
                },
                containerColor = Surface2
            )
        }
    }
}
