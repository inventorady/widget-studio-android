package com.m3widgetstudio.app.data.system

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.speech.RecognizerIntent
import com.m3widgetstudio.app.domain.model.QuoteFactItem
import com.m3widgetstudio.app.domain.model.TicTacToeState
import java.net.URLEncoder

enum class ToggleType(val label: String) {
    WIFI("Wi-Fi"),
    BLUETOOTH("Bluetooth"),
    VOLUME("Sound"),
    DISPLAY("Display")
}

object QuotesAndGameEngine {
    val quotes = listOf(
        QuoteFactItem("Simplicity is about subtracting the obvious and adding the meaningful.", "John Maeda", "Design Quote"),
        QuoteFactItem("Good design is as little design as possible.", "Dieter Rams", "Design Quote"),
        QuoteFactItem("A single lightning bolt reaches temperatures five times hotter than the sun’s surface.", "Earth Science", "Daily Fact"),
        QuoteFactItem("Octopuses have three hearts and blue copper-based blood.", "Marine Biology", "Daily Fact"),
        QuoteFactItem("Material You generates harmonious tonal palettes directly from wallpaper hue.", "M3 Guidelines", "Design Tip"),
        QuoteFactItem("Consistency creates trust; expressive motion creates delight.", "M3 Widget Studio", "Studio Note")
    )

    fun makeMove(current: TicTacToeState, cellIndex: Int): TicTacToeState {
        if (cellIndex !in 0..8) return current
        if (current.winner.isNotEmpty() || current.cellAt(cellIndex) != ' ') return current
        val chars = current.board.toCharArray()
        chars[cellIndex] = current.nextTurn
        val nextBoard = String(chars)
        val win = checkWinner(nextBoard)
        val nextPlayer = if (current.nextTurn == 'X') 'O' else 'X'
        return TicTacToeState(board = nextBoard, nextTurn = nextPlayer, winner = win)
    }

    fun checkWinner(board: String): String {
        val lines = arrayOf(
            intArrayOf(0, 1, 2), intArrayOf(3, 4, 5), intArrayOf(6, 7, 8),
            intArrayOf(0, 3, 6), intArrayOf(1, 4, 7), intArrayOf(2, 5, 8),
            intArrayOf(0, 4, 8), intArrayOf(2, 4, 6)
        )
        for (line in lines) {
            val a = board[line[0]]
            if (a != ' ' && a == board[line[1]] && a == board[line[2]]) return a.toString()
        }
        return if (board.none { it == ' ' }) "DRAW" else ""
    }
}

object SystemLaunchers {

    fun openQuickToggle(context: Context, type: ToggleType) {
        val intent = when (type) {
            ToggleType.WIFI -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
            } else Intent(Settings.ACTION_WIFI_SETTINGS)
            ToggleType.BLUETOOTH -> Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
            ToggleType.VOLUME -> if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                Intent(Settings.Panel.ACTION_VOLUME)
            } else Intent(Settings.ACTION_SOUND_SETTINGS)
            ToggleType.DISPLAY -> Intent(Settings.ACTION_DISPLAY_SETTINGS)
        }.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }

        if (runCatching { context.startActivity(intent) }.isFailure) {
            runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
    }

    fun launchWebSearch(context: Context, query: String): Boolean {
        val clean = query.trim()
        if (clean.isEmpty()) return false
        val web = Intent(Intent.ACTION_WEB_SEARCH).apply {
            putExtra(SearchManager.QUERY, clean)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(web) }.isSuccess) return true
        val browser = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=${URLEncoder.encode(clean, "UTF-8")}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(browser) }.isSuccess
    }

    fun voiceSearchIntent(): Intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to search…")
    }

    fun launchContact(context: Context, contactUri: String, phone: String): Boolean {
        if (contactUri.isNotBlank()) {
            val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(contactUri)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(viewIntent) }.isSuccess) return true
        }
        if (phone.isNotBlank()) {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phone)}")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (runCatching { context.startActivity(dialIntent) }.isSuccess) return true
        }
        return false
    }

    fun openCalendar(context: Context): Boolean {
        val calView = Intent(Intent.ACTION_VIEW, Uri.parse("content://com.android.calendar/time/${System.currentTimeMillis()}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (runCatching { context.startActivity(calView) }.isSuccess) return true
        val mainCal = Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching { context.startActivity(mainCal) }.isSuccess
    }
}
