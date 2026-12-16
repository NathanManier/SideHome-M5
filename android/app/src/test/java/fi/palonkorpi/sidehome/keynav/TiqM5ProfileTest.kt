package fi.palonkorpi.sidehome.keynav

import android.view.KeyEvent
import org.junit.Assert.assertEquals
import org.junit.Test

class TiqM5ProfileTest {
    private fun checkKey(code: Int, intent: KeyIntent?, typing: Boolean = false) {
        val expected = if (intent == null) KeyDispatch.PassThrough else KeyDispatch.Handle(intent)
        assertEquals("code=$code, typing=$typing", expected, decideKeyDispatch(
            code, navEnabled = true, textFieldFocused = typing, profile = KeyProfiles.DEFAULT,
        ))
    }

    @Test fun `the M5 default keeps the directional pad distinct from soft keys`() {
        assertEquals(KeyProfiles.byId("tiq-m5"), KeyProfiles.DEFAULT)
        checkKey(KeyEvent.KEYCODE_DPAD_LEFT, KeyIntent.NavLeft)
        checkKey(KeyEvent.KEYCODE_DPAD_RIGHT, KeyIntent.NavRight)
        for (typing in listOf(false, true)) {
            checkKey(KeyEvent.KEYCODE_DPAD_UP, KeyIntent.NavUp, typing)
            checkKey(KeyEvent.KEYCODE_DPAD_DOWN, KeyIntent.NavDown, typing)
            checkKey(KeyEvent.KEYCODE_DPAD_CENTER, KeyIntent.Select, typing)
            checkKey(KeyEvent.KEYCODE_ENTER, KeyIntent.Select, typing)
            checkKey(KeyEvent.KEYCODE_NUMPAD_ENTER, KeyIntent.Select, typing)
            checkKey(KeyEvent.KEYCODE_SOFT_LEFT, KeyIntent.OpenDrawer, typing)
            checkKey(KeyEvent.KEYCODE_MENU, KeyIntent.OpenDrawer, typing)
            checkKey(KeyEvent.KEYCODE_SOFT_RIGHT, KeyIntent.Back, typing)
            checkKey(KeyEvent.KEYCODE_BACK, KeyIntent.Back, typing)
        }
    }

    @Test fun `phone and numpad digits navigate outside search and type inside search`() {
        for (zero in listOf(KeyEvent.KEYCODE_0, KeyEvent.KEYCODE_NUMPAD_0)) {
            checkKey(zero, KeyIntent.OpenDrawer)
            for (n in 1..9) checkKey(zero + n, KeyIntent.QuickIndex(n))
            for (n in 0..9) checkKey(zero + n, null, typing = true)
        }
        checkKey(KeyEvent.KEYCODE_STAR, KeyIntent.Back)
        checkKey(KeyEvent.KEYCODE_POUND, KeyIntent.Select)
        for (code in listOf(
            KeyEvent.KEYCODE_STAR, KeyEvent.KEYCODE_POUND, KeyEvent.KEYCODE_DEL,
            KeyEvent.KEYCODE_DPAD_LEFT, KeyEvent.KEYCODE_DPAD_RIGHT,
        )) checkKey(code, null, typing = true)
    }

    @Test fun `system and playback controls pass through even with navigation enabled`() {
        for (code in listOf(
            KeyEvent.KEYCODE_CALL, KeyEvent.KEYCODE_ENDCALL, KeyEvent.KEYCODE_POWER,
            KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_VOLUME_DOWN, KeyEvent.KEYCODE_HOME,
            KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_MEDIA_NEXT, KeyEvent.KEYCODE_MEDIA_PREVIOUS,
        )) {
            checkKey(code, null)
            checkKey(code, null, typing = true)
        }
    }

    @Test fun `turning navigation off frees every M5 binding`() {
        val profile = KeyProfiles.DEFAULT
        for (code in profile.bindings.keys) {
            assertEquals(KeyDispatch.PassThrough, decideKeyDispatch(code, false, false, profile))
            assertEquals(KeyDispatch.PassThrough, decideKeyDispatch(code, false, true, profile))
        }
    }
}
