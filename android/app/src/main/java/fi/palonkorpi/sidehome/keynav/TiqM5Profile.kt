package fi.palonkorpi.sidehome.keynav

import android.view.KeyEvent

// The M5 has a real directional pad alongside its digits. The SP-01's Sundial mapping
// treats left/right as soft keys and uses media transport for navigation instead.
// Keep music/phone controls free and let TT9 use digits, *, # and cursor keys in search.
private val m5Navigation = mapOf(
    KeyEvent.KEYCODE_DPAD_UP to KeyIntent.NavUp,
    KeyEvent.KEYCODE_DPAD_DOWN to KeyIntent.NavDown,
    KeyEvent.KEYCODE_DPAD_CENTER to KeyIntent.Select,
    KeyEvent.KEYCODE_ENTER to KeyIntent.Select,
    KeyEvent.KEYCODE_NUMPAD_ENTER to KeyIntent.Select,
    KeyEvent.KEYCODE_SOFT_LEFT to KeyIntent.OpenDrawer,
    KeyEvent.KEYCODE_MENU to KeyIntent.OpenDrawer,
    KeyEvent.KEYCODE_SOFT_RIGHT to KeyIntent.Back,
    KeyEvent.KEYCODE_BACK to KeyIntent.Back,
)

// Use the same layout on stock firmware and custom ROMs, regardless of reported model.
val TIQ_M5_PROFILE = KeyProfile(
    id = "tiq-m5",
    label = "TIQ Mini M5",
    typingBindings = m5Navigation,
    bindings = buildMap {
        putAll(m5Navigation)
        putAll(T9_PROFILE.bindings) // 1–9 launch favourites, * backs out, # selects.
        put(KeyEvent.KEYCODE_DPAD_LEFT, KeyIntent.NavLeft)
        put(KeyEvent.KEYCODE_DPAD_RIGHT, KeyIntent.NavRight)
        // 0 is a fallback for firmware that handles Menu/the left soft key itself.
        put(KeyEvent.KEYCODE_0, KeyIntent.OpenDrawer)
        put(KeyEvent.KEYCODE_NUMPAD_0, KeyIntent.OpenDrawer)
        for (n in 1..9) put(KeyEvent.KEYCODE_NUMPAD_0 + n, KeyIntent.QuickIndex(n))
    },
)
