package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.DemoScenario
import com.example.data.IslandStateEngine
import com.example.model.IslandActivity
import com.example.model.IslandPresentation
import com.example.model.OneUiThemePreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `app name matches UltraIsland`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("UltraIsland", appName)
    }

    @Test
    fun `island state engine expands and collapses demo scenarios cleanly`() {
        IslandStateEngine.dismissCurrentActivity()
        assertEquals(IslandActivity.Idle, IslandStateEngine.activity.value)
        assertEquals(IslandPresentation.MINIMAL_PILL, IslandStateEngine.presentation.value)

        IslandStateEngine.triggerDemoScenario(DemoScenario.WHATSAPP)
        assertTrue(IslandStateEngine.activity.value is IslandActivity.NotificationAlert)
        assertEquals(IslandPresentation.EXPANDED_CARD, IslandStateEngine.presentation.value)

        IslandStateEngine.collapseToCompact()
        assertEquals(IslandPresentation.COMPACT_SPLIT, IslandStateEngine.presentation.value)

        IslandStateEngine.dismissCurrentActivity()
        assertEquals(IslandActivity.Idle, IslandStateEngine.activity.value)
    }

    @Test
    fun `amoled obsidian preset uses pure black background`() {
        assertEquals(0xFF000000L, OneUiThemePreset.OLED_OBSIDIAN.backgroundArgb)
    }
}
