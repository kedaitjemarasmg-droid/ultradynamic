package com.example

import com.example.data.DemoScenario
import com.example.data.IslandStateEngine
import com.example.model.IslandActivity
import com.example.model.IslandPresentation
import com.example.model.OneUiThemePreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExampleUnitTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        IslandStateEngine.dismissCurrentActivity()
        Dispatchers.resetMain()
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
