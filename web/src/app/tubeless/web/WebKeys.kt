package app.tubeless.web

import androidx.compose.ui.input.key.Key
import app.tubeless.ui.AppState
import app.tubeless.ui.Screen
import app.tubeless.ui.WebTyping
import app.tubeless.ui.WebWatch
import app.tubeless.ui.playerChapterKey
import app.tubeless.ui.playerKey
import app.tubeless.ui.playerSpeedChar

/**
 * The website's keyboard shortcuts (space, K, J, L, arrows, F, M, C, T, < >, 0-9, Shift+N/P...), as the desktop app's
 * window has them (desktop Main.kt onPreviewKeyEvent): read on the page itself, so they work as soon as it opens, before
 * anything was clicked (a Compose canvas gets keys only once it has the focus). Not while a text field has the keys.
 */
object WebKeys {
    fun install(app: AppState) {
        jsOnKey { code, ch, shift, mod, alt ->
            if (WebTyping.active) return@jsOnKey false
            val key = KEYS[code] ?: return@jsOnKey false
            when {
                // Alt+←/→ on a video with chapters: the chapter before or after (Alt+← alone is the browser's Back)
                alt && (key == Key.DirectionLeft || key == Key.DirectionRight) ->
                    (app.fullscreen || app.current is Screen.Watch) && playerChapterKey(app, key == Key.DirectionRight)
                mod || alt -> false
                key == Key.T && app.current is Screen.Watch && !app.fullscreen -> { WebWatch.theater = !WebWatch.theater; true }
                app.current is Screen.Shorts -> app.shortsKeys?.invoke(key) ?: false
                app.fullscreen || app.current is Screen.Watch -> playerSpeedChar(app, ch) || playerKey(app, key, shift)
                else -> false
            }
        }
    }

    /** KeyboardEvent.code → the key the shared handlers know (by place, as the desktop's) */
    private val KEYS: Map<String, Key> = buildMap {
        for (c in 'A'..'Z') put("Key$c", LETTERS[c - 'A'])
        val digits = listOf(Key.Zero, Key.One, Key.Two, Key.Three, Key.Four, Key.Five, Key.Six, Key.Seven, Key.Eight, Key.Nine)
        for (i in 0..9) { put("Digit$i", digits[i]); put("Numpad$i", digits[i]) }
        put("Space", Key.Spacebar); put("ArrowLeft", Key.DirectionLeft); put("ArrowRight", Key.DirectionRight)
        put("ArrowUp", Key.DirectionUp); put("ArrowDown", Key.DirectionDown); put("Home", Key.MoveHome); put("End", Key.MoveEnd)
        put("Comma", Key.Comma); put("Period", Key.Period); put("Slash", Key.Slash); put("Minus", Key.Minus); put("Equal", Key.Equals)
        put("NumpadSubtract", Key.NumPadSubtract); put("NumpadAdd", Key.NumPadAdd)
        put("MediaPlayPause", Key.MediaPlayPause); put("MediaTrackNext", Key.MediaNext); put("MediaTrackPrevious", Key.MediaPrevious)
    }
}

private val LETTERS = listOf(Key.A, Key.B, Key.C, Key.D, Key.E, Key.F, Key.G, Key.H, Key.I, Key.J, Key.K, Key.L, Key.M, Key.N, Key.O,
    Key.P, Key.Q, Key.R, Key.S, Key.T, Key.U, Key.V, Key.W, Key.X, Key.Y, Key.Z)

/**
 * keydown on the page (capture: before the canvas has it); a key handled here goes no further. A text field's own
 * element (Compose's hidden textarea) and the browser's own fields keep their keys.
 */
private fun jsOnKey(f: (String, Int, Boolean, Boolean, Boolean) -> Boolean): Unit = js("""{
  window.addEventListener('keydown', function (e) {
    if (e.isComposing || e.repeat && e.code !== 'ArrowLeft' && e.code !== 'ArrowRight') return;
    var t = e.target, n = t && t.tagName;
    if (n === 'INPUT' || n === 'TEXTAREA' || (t && t.isContentEditable)) return;
    var ch = e.key && e.key.length === 1 ? e.key.codePointAt(0) : 0;
    if (f(e.code || '', ch, e.shiftKey, e.ctrlKey || e.metaKey, e.altKey)) { e.preventDefault(); e.stopPropagation(); }
  }, true);
}""")
