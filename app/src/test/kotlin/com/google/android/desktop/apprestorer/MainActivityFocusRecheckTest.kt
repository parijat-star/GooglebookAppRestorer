package com.google.android.desktop.apprestorer

import android.content.Context
import android.provider.Settings
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * In a desktop window the app stays resumed while Android's settings window is in front, so onResume doesn't run
 * when the user comes back: the permission cards must refresh when the window regains focus.
 */
@RunWith(AndroidJUnit4::class)
@Config(sdk = [35], application = android.app.Application::class, qualifiers = "w720dp-h1400dp")
class MainActivityFocusRecheckTest {

  @get:Rule val compose = createAndroidComposeRule<MainActivity>()

  @Test
  fun regainingFocus_picksUpTheServiceTurnedOnInSettings() {
    compose.onNodeWithTag("perm_grant_ACCESSIBILITY").assertExists()
    val context = ApplicationProvider.getApplicationContext<Context>()
    Settings.Secure.putString(
      context.contentResolver,
      Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
      "${context.packageName}/com.google.android.desktop.apprestorer.service.WorkspaceCaptureAccessibilityService",
    )
    compose.activityRule.scenario.onActivity {
      it.onTopResumedActivityChanged(false)
      it.onTopResumedActivityChanged(true)
    }
    compose.waitForIdle()
    compose.onNodeWithTag("perm_grant_ACCESSIBILITY").assertDoesNotExist()
    compose.onNodeWithTag("perm_granted_ACCESSIBILITY").assertExists()
  }
}
