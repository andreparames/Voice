package voice.features.bookOverview.deleteBook

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.Rule
import org.junit.runner.RunWith
import voice.core.ui.VoiceTheme

@RunWith(AndroidJUnit4::class)
class DeleteCompletedSheetTest {

  @get:Rule val compose = createComposeRule()

  private var state by
    mutableStateOf(
      DeleteCompletedViewState(
        bookCount = 2,
        fileCount = 5,
        deleteCheckBoxChecked = false,
      ),
    )
  private var confirmed = 0
  private var dismissed = 0

  @Test
  fun `the sheet shows the books and files and needs the checkbox before deleting`() {
    setContent()

    compose.onNodeWithText("2 books").assertExists()
    compose.onNodeWithText("5 audio files").assertExists()
    compose.onNodeWithText("Delete").assertIsNotEnabled()

    compose.onNodeWithText("Delete my files").performClick()
    compose.onNodeWithText("Delete").assertIsEnabled().performClick()
    compose.mainClock.advanceTimeBy(1_000)

    assertEquals(expected = 1, actual = confirmed)
  }

  @Test
  fun `while deleting the sheet shows progress and disables its controls`() {
    setContent(
      DeleteCompletedViewState(
        bookCount = 2,
        fileCount = 5,
        deleteCheckBoxChecked = true,
        deleting = true,
        processedCount = 1,
      ),
    )

    compose.onNodeWithTag("delete_completed_progress").assertExists()
    compose.onNodeWithText("Delete").assertIsNotEnabled()
    compose.onNodeWithText("Cancel").assertIsNotEnabled()
  }

  @Test
  fun `cancel closes the sheet without deleting`() {
    setContent()

    compose.onNodeWithText("Cancel").performClick()
    compose.mainClock.advanceTimeBy(1_000)

    assertEquals(expected = 0, actual = confirmed)
    assertEquals(expected = 1, actual = dismissed)
  }

  private fun setContent(
    initial: DeleteCompletedViewState =
      DeleteCompletedViewState(
        bookCount = 2,
        fileCount = 5,
        deleteCheckBoxChecked = false,
      ),
  ) {
    state = initial
    compose.setContent {
      VoiceTheme {
        DeleteCompletedSheet(
          viewState = state,
          onDismiss = { dismissed++ },
          onConfirmDeletion = { confirmed++ },
          onDeleteCheckBoxCheck = { state = state.copy(deleteCheckBoxChecked = it) },
        )
      }
    }
  }
}
