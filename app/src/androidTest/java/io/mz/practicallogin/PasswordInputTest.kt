package io.mz.practicallogin

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.verify

class PasswordInputTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun Password_Displayed() {
        val password = "password"
        composeTestRule.setContent {
            PasswordInput(
                password = password,
                onPasswordChanged = {},
                onDoneClicked = {},
            )
        }
        composeTestRule.onNodeWithTag(Tags.TAG_INPUT_PASSWORD).assert(hasText(password))
    }

    @Test
    fun Password_Changed_Triggered() {
        val password = "password"
        val onPasswordChanged: (String) -> Unit = mock()

        composeTestRule.setContent {
            PasswordInput(
                password = "",
                onPasswordChanged = onPasswordChanged,
                onDoneClicked = {},
            )
        }

        composeTestRule.onNodeWithTag(Tags.TAG_INPUT_PASSWORD).performTextInput(password)

        verify(onPasswordChanged).invoke(password)
    }

    @Test
    fun Password_Toggle_Visibility_OFF() {

        composeTestRule.setContent {
            PasswordInput(
                password = "",
                onPasswordChanged = { },
                onDoneClicked = {},
            )
        }
        composeTestRule.onNodeWithTag(Tags.TAG_PASSWORD_INVISIBLE).assertIsDisplayed()
    }

    @Test
    fun Password_Toggle_Visibility_ON() {

        composeTestRule.setContent {
            PasswordInput(
                password = "",
                onPasswordChanged = { },
                onDoneClicked = {},
            )
        }
        composeTestRule.onNodeWithTag(Tags.TAG_PASSWORD_INVISIBLE).performClick()
        composeTestRule.onNodeWithTag(Tags.TAG_PASSWORD_VISIBLE).assertIsDisplayed()
    }
}
