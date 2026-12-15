package com.m3widgetstudio.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainActivityLaunchTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun mainActivityLaunchesAndDisplaysPrimaryNavigationTabs() {
        composeRule.onNodeWithText("M3 Widget Studio").assertIsDisplayed()
        composeRule.onNodeWithText("Home").assertIsDisplayed()
        composeRule.onNodeWithText("Gallery").assertIsDisplayed()
        composeRule.onNodeWithText("Categories").assertIsDisplayed()
        composeRule.onNodeWithText("Favorites").assertIsDisplayed()
        composeRule.onNodeWithText("My Widgets").assertIsDisplayed()
    }

    @Test
    fun bottomNavigationSwitchesBetweenAllCoreTabs() {
        composeRule.onNodeWithText("Gallery").performClick()
        composeRule.onNodeWithText("Widget Gallery").assertIsDisplayed()

        composeRule.onNodeWithText("Categories").performClick()
        composeRule.onNodeWithText("Explore all 6 functional Material You widget collections.").assertIsDisplayed()

        composeRule.onNodeWithText("Favorites").performClick()
        composeRule.onNodeWithText("Quick-access starred Material You widget designs ready for your home screen.").assertIsDisplayed()

        composeRule.onNodeWithText("My Widgets").performClick()
        composeRule.onNodeWithText("My Widgets").assertIsDisplayed()
    }

    @Test
    fun studioOpensFromGalleryUpdatesControlsAndResets() {
        composeRule.onNodeWithText("Gallery").performClick()
        composeRule.onAllNodesWithText("Studio").onFirst().performClick()

        composeRule.onNodeWithText("Customization Studio").assertIsDisplayed()
        composeRule.onNodeWithText("Identity & Supported Sizes").assertIsDisplayed()

        composeRule.onNodeWithText("Widget Name").performTextReplacement("Custom Phase 3 Clock")
        composeRule.onNodeWithText("Custom Phase 3 Clock").assertIsDisplayed()

        composeRule.onNodeWithText("Reset").performClick()
        composeRule.onNodeWithText("Minimal M3 Clock").assertIsDisplayed()
    }

    @Test
    fun settingsAndAboutScreensOpenCleanly() {
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Theme & Dynamic Material You").assertIsDisplayed()
        composeRule.onNodeWithText("Default 24-Hour Clock").assertIsDisplayed()

        composeRule.onNodeWithText("About App").performScrollTo().performClick()
        composeRule.onNodeWithText("About M3 Widget Studio").assertIsDisplayed()
    }

    @Test
    fun settingsPrivacyPolicyAndFeedbackScreensValidateCleanly() {
        composeRule.onNodeWithContentDescription("Settings").performClick()
        composeRule.onNodeWithText("Privacy Policy").performScrollTo().performClick()
        composeRule.onNodeWithText("Privacy Policy").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithText("Send Feedback / Report Bug").performScrollTo().performClick()
        composeRule.onNodeWithText("Feedback & Bug Report").assertIsDisplayed()
    }

    @Test
    fun folderStudioOpensFromHomeAndCreatesNewFolder() {
        composeRule.onNodeWithText("Folders").performScrollTo().performClick()
        composeRule.onNodeWithText("Folder Studio").assertIsDisplayed()
        composeRule.onNodeWithText("New Folder").performClick()
        composeRule.onNodeWithText("Folder Name").assertIsDisplayed()
    }

    @Test
    fun templateGalleryAndTroubleshootingWizardOpenFromHome() {
        composeRule.onNodeWithText("Templates").performScrollTo().performClick()
        composeRule.onNodeWithText("Template Gallery").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Back").performClick()

        composeRule.onNodeWithText("Permission & OEM Troubleshooting Wizard").performScrollTo().performClick()
        composeRule.onNodeWithText("Permission & OEM Wizard").assertIsDisplayed()
        composeRule.onNodeWithText("Battery Optimization Exemption").assertIsDisplayed()
    }

    @Test
    fun searchWidgetStudioOpensFromHome() {
        composeRule.onNodeWithText("Search Studio").performScrollTo().performClick()
        composeRule.onNodeWithText("Search Widget Studio").assertIsDisplayed()
        composeRule.onNodeWithText("Designs (20)").assertIsDisplayed()
    }
}
