package chronos.skyco.online.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import java.util.UUID

class PersonalEventComposeTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun createEvent_cancelDeletion_thenConfirmDeletion() {
        val title = "Compose journey ${UUID.randomUUID()}"

        composeRule.setContent { ChronosApp(engine = null) }

        composeRule.onNodeWithTag("tab-events").performClick()
        composeRule.onNodeWithTag("personal-event-calendar-ad").performClick()
        composeRule.onNodeWithTag("personal-event-title").performTextInput(title)
        composeRule.onNodeWithTag("personal-event-date").performTextInput("2026-04-14")
        composeRule.onNodeWithTag("save-personal-event").performClick()

        // The title field itself contains the entered text before persistence.
        // Wait for the event-row action, which only appears after the saved row renders.
        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("delete-personal-event")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("delete-personal-event").performClick()
        composeRule.onNodeWithTag("cancel-delete-personal-event").performClick()
        composeRule.onNodeWithTag("delete-personal-event").assertExists()

        composeRule.onNodeWithTag("delete-personal-event").performClick()
        composeRule.onNodeWithTag("confirm-delete-personal-event").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("delete-personal-event")
                .fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("delete-personal-event").assertDoesNotExist()
    }

    @Test
    fun savedEventRemainsAfterLeavingAndReturningToEvents() {
        val title = "Navigation persistence ${UUID.randomUUID()}"

        composeRule.setContent { ChronosApp(engine = null) }

        composeRule.onNodeWithTag("tab-events").performClick()
        composeRule.onNodeWithTag("personal-event-calendar-ad").performClick()
        composeRule.onNodeWithTag("personal-event-title").performTextInput(title)
        composeRule.onNodeWithTag("personal-event-date").performTextInput("2026-04-14")
        composeRule.onNodeWithTag("save-personal-event").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithTag("delete-personal-event")
                .fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("tab-calendar").performClick()
        composeRule.onNodeWithTag("tab-events").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText(title).assertExists()
    }
}
