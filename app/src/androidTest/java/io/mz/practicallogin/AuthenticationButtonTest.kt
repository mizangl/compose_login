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

class AuthenticationButtonTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun Sign_In_Action_Displayed() {
        composeTestRule.setContent {
            AuthenticationButton(
                authenticationMode = AuthenticationMode.SIGN_IN,
                enableAuthentication = true,
            )
        }

        composeTestRule.onNodeWithText(context.getString(R.string.action_sign_in)).assertIsDisplayed()
    }

    @Test
    fun Sign_Up_Action_Displayed() {
        composeTestRule.setContent {
            AuthenticationButton(
                authenticationMode = AuthenticationMode.SIGN_UP,
                enableAuthentication = true,
            )
        }

        composeTestRule.onNodeWithText(context.getString(R.string.action_sign_up)).assertIsDisplayed()
    }

    @Test
    fun Authenticate_Triggered() {
        val onAuthenticated: () -> Unit = mock()
        composeTestRule.setContent {
            AuthenticationButton(
                authenticationMode = AuthenticationMode.SIGN_IN,
                enableAuthentication = true,
                onAuthenticated = onAuthenticated
            )
        }

        composeTestRule.onNodeWithText(context.getString(R.string.action_sign_in)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.action_sign_in)).performClick()

        verify(onAuthenticated).invoke()
    }
}
