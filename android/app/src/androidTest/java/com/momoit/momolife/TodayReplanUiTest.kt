package com.momoit.momolife

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.momoit.momolife.core.AppDestination
import com.momoit.momolife.core.AppLanguage
import com.momoit.momolife.core.ThemePreference
import com.momoit.momolife.ui.screens.TodayScreen
import com.momoit.momolife.ui.theme.MomoLifeTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate
import java.time.LocalTime

@RunWith(AndroidJUnit4::class)
class TodayReplanUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun replanTappedReminderB_showsTitle_dismissChangesNeither_confirmReschedulesOnlyB() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = MomoViewModel(app, SavedStateHandle())

        composeRule.setContent {
            MomoLifeTheme {
                TodayScreen(vm = vm)
            }
        }

        composeRule.waitUntil(5000) { vm.vaultInitialized && vm.records.isNotEmpty() }
        vm.updateLanguage(AppLanguage.EN)
        vm.updateTheme(ThemePreference.LIGHT)
        if (vm.comfortMode) vm.toggleComfortMode()
        vm.restoreSampleData()
        composeRule.waitUntil(5000) {
            vm.records.any { it.id == "r1" && it.dueTime == LocalTime.of(14, 0) } &&
                vm.records.any { it.id == "r2" && it.dueTime == LocalTime.of(17, 30) }
        }

        val originalA = vm.records.first { it.id == "r1" }
        val originalB = vm.records.first { it.id == "r2" }

        composeRule.onNodeWithText("NEXT ACTION").assertIsDisplayed()
        composeRule.onNodeWithText("Missed at 2:00 PM", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("LATER TODAY").assertIsDisplayed()

        // 1. Tap Reminder B in LATER TODAY -> Find a better time -> verify B's title is displayed in the sheet
        composeRule.onNodeWithText("Honda Activa periodic service", substring = true).performClick()
        composeRule.onNodeWithText("Find a better time").performClick()
        composeRule.onNodeWithTag("replanTargetTitle").assertIsDisplayed()
        composeRule.onNodeWithTag("replanTargetTitle").assertTextEquals("Honda Activa periodic service")

        // 2. Dismiss sheet -> neither A nor B should change
        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.waitForIdle()
        assertEquals(originalA.dueDate, vm.records.first { it.id == "r1" }.dueDate)
        assertEquals(originalA.dueTime, vm.records.first { it.id == "r1" }.dueTime)
        assertEquals(originalB.dueDate, vm.records.first { it.id == "r2" }.dueDate)
        assertEquals(originalB.dueTime, vm.records.first { it.id == "r2" }.dueTime)

        // 3. Reopen B -> Find a better time -> pick Tomorrow slot -> Confirm New Time -> only B updates!
        composeRule.onNodeWithText("Honda Activa periodic service", substring = true).performClick()
        composeRule.onNodeWithText("Find a better time").performClick()
        composeRule.onNodeWithTag("replanTargetTitle").assertTextEquals("Honda Activa periodic service")

        val tomorrowSlot = vm.clock.suggestReplanSlots().last()
        composeRule.onNodeWithText(tomorrowSlot.labelEn).performClick()
        composeRule.onNodeWithText("Confirm New Time").performClick()

        composeRule.waitUntil(5000) {
            vm.records.first { it.id == "r2" }.dueDate == tomorrowSlot.date &&
                vm.records.first { it.id == "r2" }.dueTime == tomorrowSlot.time
        }
        val afterA = vm.records.first { it.id == "r1" }
        assertEquals(LocalDate.of(2026, 12, 9), afterA.dueDate)
        assertEquals(LocalTime.of(14, 0), afterA.dueTime)
        assertEquals(originalA.version, afterA.version)
    }

    @Test
    fun todayAddButtonOpensCapture_andDismissNextActionDoesNotDeleteRecord() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = MomoViewModel(app, SavedStateHandle())

        composeRule.setContent {
            MomoLifeTheme {
                TodayScreen(vm = vm)
            }
        }

        composeRule.waitUntil(5000) { vm.vaultInitialized && vm.records.isNotEmpty() }
        vm.updateLanguage(AppLanguage.EN)
        vm.updateTheme(ThemePreference.LIGHT)
        if (vm.comfortMode) vm.toggleComfortMode()
        vm.restoreSampleData()
        composeRule.waitForIdle()

        composeRule.onNodeWithText("Dismiss").performClick()
        composeRule.waitForIdle()
        assertTrue(vm.dismissedTodayIds.contains("r1"))
        assertTrue(vm.records.any { it.id == "r1" })

        composeRule.onNodeWithTag("todayAddButton").performClick()
        composeRule.waitForIdle()
        assertEquals(AppDestination.CAPTURE, vm.destination)
    }
}
