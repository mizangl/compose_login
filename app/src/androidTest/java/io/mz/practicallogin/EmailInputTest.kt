package io.mz.practicallogin

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.kotlin.verify

class EmailInputTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun Email_Displayed() {
        val email = "martin.zangl@gmail.com"
        composeTestRule.setContent {
            EmailInput(
                email = email,
                onNextClicked = {},
                onEmailChanged = {},
            )
        }
        composeTestRule.onNodeWithTag(Tags.TAG_INPUT_EMAIL).assert(hasText(email))
    }

    @Test
    fun Email_Changed_Triggered() {
        val username = "martin.zangl"
        val domain = "@gmail.com"
        val onEmailChanged: (String) -> Unit = mock()

        composeTestRule.setContent {
            EmailInput(
                email = domain,
                onNextClicked = {},
                onEmailChanged = onEmailChanged,
            )
        }

        composeTestRule.onNodeWithTag(Tags.TAG_INPUT_EMAIL).performTextInput(username)

        verify(onEmailChanged).invoke(username + domain)
    }
}
