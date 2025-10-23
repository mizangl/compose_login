package io.mz.practicallogin

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test

class PasswordRequirementsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun Password_Requirements_Displayed_As_Not_Satisfied() {
        val satisfiedRequirements = listOf(PasswordRequirements.CAPITAL_LETTER, PasswordRequirements.NUMBER)
        composeTestRule.setContent {
            PasswordsRequirements(
                satisfiedRequirements = satisfiedRequirements
            )
        }

        val requirementNeeded = context.getString(PasswordRequirements.EIGHT_CHARACTERS.label)
        val requirementCapitalLetter = context.getString(PasswordRequirements.CAPITAL_LETTER.label)
        val requirementDigit = context.getString(PasswordRequirements.CAPITAL_LETTER.label)

        composeTestRule.onNodeWithText(context.getString(R.string.password_requirement_needed,
            requirementNeeded)).assertIsDisplayed()

        composeTestRule.onNodeWithText(context.getString(R.string.password_requirement_satisfied,
            requirementCapitalLetter)).assertIsDisplayed()

        composeTestRule.onNodeWithText(context.getString(R.string.password_requirement_satisfied,
            requirementDigit)).assertIsDisplayed()
    }


}