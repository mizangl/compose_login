package io.mz.practicallogin

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test

class AuthenticationTitleTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun Sign_In_Title_Displayed() {
        composeTestRule.setContent {
            AuthenticationTitle(authenticationMode = AuthenticationMode.SIGN_IN)
        }
        composeTestRule.onNodeWithText(context.getString(R.string.label_sign_in_to_account))
            .assertIsDisplayed()
    }

    @Test
    fun Sign_Up_Title_Displayed() {
        composeTestRule.setContent {
            AuthenticationTitle(authenticationMode = AuthenticationMode.SIGN_UP)
        }
        composeTestRule.onNodeWithText(context.getString(R.string.label_sign_up_for_account))
            .assertIsDisplayed()
    }
}
