package com.google.android.desktop.apprestorer

import com.google.android.desktop.apprestorer.Fixtures.FakeNode
import com.google.android.desktop.apprestorer.model.WindowBounds
import com.google.android.desktop.apprestorer.restore.captionGrabPoint
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Where a restore presses to drag a window. Chrome draws its tab strip under the caption, so the caption's middle is
 * a tab: a drag there selects the tab and opens its menu, and the window stays put. The app chip at the left is
 * always WMShell's own.
 */
class CaptionGrabPointTest {
  private val sysui = "com.android.systemui"
  private fun id(name: String) = Fixtures.id(name, sysui)

  @Test
  fun grabsTheAppChipWhenTheCaptionHasOne() {
    val caption = FakeNode(
      viewIdResourceName = id("desktop_mode_caption"),
      boundsInScreen = WindowBounds(360, 156, 2201, 252),
      children = listOf(
        FakeNode(
          viewIdResourceName = id("caption_handle"),
          boundsInScreen = WindowBounds(360, 156, 2201, 252),
          children = listOf(
            FakeNode(viewIdResourceName = id("open_menu_button"), boundsInScreen = WindowBounds(384, 168, 488, 240)),
            FakeNode(viewIdResourceName = id("minimize_window"), boundsInScreen = WindowBounds(1960, 168, 2032, 240)),
          ),
        ),
      ),
    )
    assertEquals(436f to 204f, captionGrabPoint(caption))
  }

  @Test
  fun fallsBackToTheMiddleOfTheCaptionHandle() {
    val caption = FakeNode(
      viewIdResourceName = id("desktop_mode_caption"),
      boundsInScreen = WindowBounds(0, 100, 1000, 196),
      children = listOf(FakeNode(viewIdResourceName = id("caption_handle"), boundsInScreen = WindowBounds(200, 100, 800, 196))),
    )
    assertEquals(500f to 148f, captionGrabPoint(caption))
  }

  @Test
  fun fallsBackToTheMiddleOfTheCaption() {
    val caption = FakeNode(viewIdResourceName = id("desktop_mode_caption"), boundsInScreen = WindowBounds(0, 100, 1000, 196))
    assertEquals(500f to 148f, captionGrabPoint(caption))
  }

  @Test
  fun ignoresAnEmptyAppChip() {
    val caption = FakeNode(
      viewIdResourceName = id("desktop_mode_caption"),
      boundsInScreen = WindowBounds(0, 100, 1000, 196),
      children = listOf(FakeNode(viewIdResourceName = id("open_menu_button"), boundsInScreen = WindowBounds(0, 0, 0, 0))),
    )
    assertEquals(500f to 148f, captionGrabPoint(caption))
  }
}
