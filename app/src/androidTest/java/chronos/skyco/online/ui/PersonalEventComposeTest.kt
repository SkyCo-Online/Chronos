package chronos.skyco.online.ui

import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertExists
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.waitUntil
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodes
import chronos.skyco.online.ChronosApp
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
        composeRule.onNodeWithTag("personal-event-title").performTextInput(title)
        composeRule.onNodeWithTag("personal-event-date").performTextInput("2026-04-14")
        composeRule.onNodeWithTag("save-personal-event").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodes(hasText(title)).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("delete-personal-event").performClick()
        composeRule.onNodeWithTag("cancel-delete-personal-event").performClick()
        composeRule.onAllNodes(hasText(title)).onFirst().assertExists()

        composeRule.onNodeWithTag("delete-personal-event").performClick()
        composeRule.onNodeWithTag("confirm-delete-personal-event").performClick()

        composeRule.waitUntil(timeoutMillis = 10_000) {
            composeRule.onAllNodes(hasText(title)).fetchSemanticsNodes().isEmpty()
        }
        composeRule.onAllNodes(hasText(title)).onFirst().assertDoesNotExist()
    }
}
