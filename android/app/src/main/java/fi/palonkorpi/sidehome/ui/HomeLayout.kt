package fi.palonkorpi.sidehome.ui

/**
 * Home on the M5. All inputs are window dp, so a 480×640 panel at 2× gets the same treatment
 * as 240×320 at 1×. Reserve all four shortcuts even on an empty home, so adding one doesn't shrink
 * the clock. The drawer button and page dots must stay clear of both the rows and system bars.
 */
internal data class HomeLayout(
    val width: Float,
    val height: Float,
    val statusBar: Float,
    val navigationBar: Float,
    val fontScale: Float,
) {
    private val usable = (height - statusBar - navigationBar).coerceAtLeast(0f)
    val compact = width < 350f || usable < 410f || fontScale > 1.1f
    val top = statusBar + 12f
    val bottom = navigationBar + 38f
    val row = (usable * 0.13f).toInt().coerceIn(22, 44)
    val date = 22f
    val dateGap = 4f
    val labelLimit = minOf(23f, row / 1.4f)
    // Allow 3.5 em across for "12:58 pm", both gutters, and a gap before the smaller suffix.
    // Keep a little slack vertically for font metrics and dp-to-pixel rounding.
    private val clockSpace = height - top - bottom - date - dateGap - 4 * row
    val clockLimit = minOf(78f, (width - 40f) / 3.5f, (clockSpace - 4f) / 1.3f).coerceAtLeast(18f)
}
