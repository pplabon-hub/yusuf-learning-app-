package com.example

import android.app.AlarmManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.ai.parseSafeJsonObject
import com.example.notifications.StudyReminderManager
import com.example.ui.components.PlasmorphicBouncyButton
import com.example.ui.components.PlasmorphicCard
import com.example.ui.components.PlasmorphicSpringNavTab
import com.example.ui.theme.PlasmaPink
import com.example.ui.theme.YusufLearnTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `app name matches Yusuf Learn`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Yusuf Learn", appName)
    }

    @Test
    fun `manifest declares required permissions for audio and notifications`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val perms = pkgInfo.requestedPermissions?.toSet().orEmpty()
        assertTrue(perms.contains(android.Manifest.permission.INTERNET))
        assertTrue(perms.contains(android.Manifest.permission.RECORD_AUDIO))
        assertTrue(perms.contains(android.Manifest.permission.POST_NOTIFICATIONS))
        assertTrue(perms.contains(android.Manifest.permission.VIBRATE))
    }

    @Test
    fun `study reminder schedules and cancels alarm cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val shadowAlarm = Shadows.shadowOf(alarmManager)

        StudyReminderManager.scheduleDailyReminder(context, 18, 30)
        assertEquals(1, shadowAlarm.scheduledAlarms.size)

        StudyReminderManager.cancelDailyReminder(context)
        assertEquals(0, shadowAlarm.scheduledAlarms.size)
    }

    @Test
    fun `parseSafeJsonObject parses fenced Gemini JSON payload`() {
        val obj = parseSafeJsonObject("```json\n{\"title\":\"Bangla Fun\",\"correctIndex\":2}\n```", "empty")
        assertEquals("Bangla Fun", obj.getString("title"))
        assertEquals(2, obj.getInt("correctIndex"))
    }

    @Test
    fun `plasmorphic bouncy button triggers click action`() {
        var clicked = false
        composeTestRule.setContent {
            YusufLearnTheme {
                PlasmorphicCard(animateBorder = false) {
                    PlasmorphicBouncyButton(
                        onClick = { clicked = true },
                        modifier = Modifier.testTag("test_plasma_button")
                    ) {
                        Text("Play Now")
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("test_plasma_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(clicked)
    }

    @Test
    fun `spring animated navigation tab triggers click cleanly`() {
        var tabSelected = false
        composeTestRule.setContent {
            YusufLearnTheme {
                PlasmorphicSpringNavTab(
                    label = "Learn",
                    icon = Icons.Default.Home,
                    selected = false,
                    accentColor = PlasmaPink,
                    onClick = { tabSelected = true },
                    modifier = Modifier.testTag("test_spring_tab")
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("test_spring_tab").performClick()
        composeTestRule.waitForIdle()
        assertTrue(tabSelected)
    }
}
