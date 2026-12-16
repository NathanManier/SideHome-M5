package fi.palonkorpi.sidehome.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TiqDisplayTest {
    @Test fun fourShortcutsClearTheClockAndDrawer() {
        for (width in listOf(240f, 270f, 320f)) {
            for (height in listOf(320f, 360f, 427f)) {
                for (navigation in listOf(0f, 24f, 48f)) {
                    for (scale in listOf(1f, 1.3f, 1.75f)) {
                        val ui = HomeLayout(width, height, 24f, navigation, scale)
                        assertTrue(ui.compact)
                        assertTrue(ui.top >= ui.statusBar && ui.bottom >= navigation + 36f)
                        val used = ui.top + 1.3f * ui.clockLimit + ui.date +
                            ui.dateGap + 4 * ui.row + ui.bottom
                        assertTrue("Used $used dp on $ui", used <= height)
                        assertTrue(ui.clockLimit * 3.5f <= width - 39.9f)
                        assertTrue(ui.labelLimit * 1.4f <= ui.row + 0.01f)
                    }
                }
            }
        }
    }

    @Test fun normalLayoutIsUnchangedUnlessExtraSpaceIsNeeded() {
        assertFalse(HomeLayout(480f, 640f, 24f, 48f, 1f).compact)
        assertTrue(HomeLayout(480f, 640f, 24f, 48f, 1.5f).compact)
    }
}
