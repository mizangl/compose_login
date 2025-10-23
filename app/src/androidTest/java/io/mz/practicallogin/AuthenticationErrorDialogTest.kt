package io.mz.practicallogin

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.verify

class AuthenticationErrorDialogTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun Error_Dialog_Is_Displayed() {
        val error = "Error Test"
        composeTestRule.setContent {
            AuthenticationErrorDialog(
                error = error,
                dismissError = {},
            )
        }

        composeTestRule.onNodeWithText(error).assertIsDisplayed()
    }

    @Test
    fun Error_Dialog_Is_Dismissed() {
        val onDismiss: () -> Unit = mock()
        composeTestRule.setContent {
            AuthenticationErrorDialog(
                error = "Error",
                dismissError = onDismiss,
            )
        }

        composeTestRule.onNodeWithText(context.getString(R.string.error_action)).performClick()

        verify(onDismiss).invoke()
    }
}
