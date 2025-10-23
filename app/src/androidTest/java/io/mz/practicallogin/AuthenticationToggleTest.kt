package io.mz.practicallogin

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.verify

class AuthenticationToggleTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun Already_Have_Account_Displayed() {
        composeTestRule.setContent {
            ToggleAuthenticationMode(
                authenticationMode = AuthenticationMode.SIGN_UP,
            )
        }
        composeTestRule.onNodeWithTag(Tags.TAG_AUTHENTICATE_TOGGLE)
            .assertTextEquals(context.getString(R.string.action_already_have_account))
    }

    @Test
    fun Need_Account_Displayed() {
        composeTestRule.setContent {
            ToggleAuthenticationMode(
                authenticationMode = AuthenticationMode.SIGN_IN,
            )
        }
        composeTestRule.onNodeWithTag(Tags.TAG_AUTHENTICATE_TOGGLE)
            .assertTextEquals(context.getString(R.string.action_need_account))
    }

    @Test
    fun Toggle_Account_Triggered() {
        val toggleAuthentication:() -> Unit = mock()
        composeTestRule.setContent {
            ToggleAuthenticationMode(
                authenticationMode = AuthenticationMode.SIGN_IN,
                toggleAuthentication = toggleAuthentication
            )
        }
        composeTestRule.onNodeWithTag(Tags.TAG_AUTHENTICATE_TOGGLE).performClick()
        verify(toggleAuthentication).invoke()
    }

}
