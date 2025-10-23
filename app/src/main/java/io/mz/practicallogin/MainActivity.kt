@file:OptIn(ExperimentalMaterial3Api::class)

package io.mz.practicallogin

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.mz.practicallogin.ui.theme.PracticalLoginTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Authentication()
        }
    }
}

@Composable
fun Authentication() {
    val viewModel: AuthenticationViewModel = viewModel()

    PracticalLoginTheme {
        AuthenticationContent(
            modifier = Modifier.fillMaxSize(),
            authenticationState = viewModel.uiState.collectAsState().value,
            handleEvent = viewModel::handleEvent,
        )
    }
}

@Composable
fun AuthenticationContent(
    modifier: Modifier = Modifier,
    authenticationState: AuthenticationState,
    handleEvent: (event: AuthenticationEvent) -> Unit
 
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        if (authenticationState.isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.testTag(Tags.TAG_PROGRESS)
            )
        } else {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(32.dp))
                AuthenticationTitle(
                    authenticationMode = authenticationState.authenticationMode,
                )
                Spacer(modifier = Modifier.height(40.dp))

                Card(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                ) {
                    AuthenticationForm(
                        modifier = Modifier.fillMaxWidth(),
                        authenticationMode = authenticationState.authenticationMode,
                        email = authenticationState.email,
                        onEmailChanged = { email ->
                            handleEvent(
                                AuthenticationEvent.EmailChanged(
                                    email
                                )
                            )
                        },
                        password = authenticationState.password,
                        onPasswordChanged = { password ->
                            handleEvent(
                                AuthenticationEvent.PasswordChanged(
                                    password
                                )
                            )
                        },
                        onDoneClicked = { handleEvent(AuthenticationEvent.Authenticate) },
                        satisfiedRequirements = authenticationState.passwordRequirements,
                        enableAuthentication = authenticationState.isFormValid(),
                        toggleMode = { handleEvent(AuthenticationEvent.ToggleAuthenticationMode) }
                    )

                    authenticationState.error?.let { error ->
                        AuthenticationErrorDialog(
                            error = error,
                            dismissError = { handleEvent(AuthenticationEvent.ErrorDismissed) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AuthenticationForm(
    modifier: Modifier = Modifier,
    authenticationMode: AuthenticationMode,
    email: String?,
    onEmailChanged: (email: String) -> Unit,
    password: String?,
    onPasswordChanged: (password: String) -> Unit,
    onDoneClicked: () -> Unit,
    satisfiedRequirements: List<PasswordRequirements>,
    enableAuthentication: Boolean = false,
    toggleMode: () -> Unit,
) {

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val focusRequester = remember { FocusRequester() }

        EmailInput(
            modifier = Modifier.fillMaxWidth(),
            email = email,
            onEmailChanged = onEmailChanged,
            onNextClicked = {
                focusRequester.requestFocus()
            },
        )

        PasswordInput(
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester),
            password = password,
            onPasswordChanged = onPasswordChanged,
            onDoneClicked = onDoneClicked,
        )

        AnimatedVisibility(
            visible = authenticationMode == AuthenticationMode.SIGN_UP,
        ) {
            PasswordsRequirements(
                satisfiedRequirements = satisfiedRequirements,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))

        AuthenticationButton(
            authenticationMode = authenticationMode,
            enableAuthentication = enableAuthentication,
            onAuthenticated = { onDoneClicked() },
        )

        Spacer(modifier = Modifier.weight(1f))

        ToggleAuthenticationMode(
            modifier = Modifier.fillMaxWidth(),
            authenticationMode = authenticationMode,
            toggleAuthentication = toggleMode,
        )
    }
}

@Composable
fun AuthenticationTitle(
    modifier: Modifier = Modifier,
    authenticationMode: AuthenticationMode,
) {
    Text(
        modifier = modifier,
        text = if (authenticationMode == AuthenticationMode.SIGN_IN) stringResource(R.string.label_sign_in_to_account)
        else stringResource(R.string.label_sign_up_for_account),
        fontSize = 24.sp,
        fontWeight = FontWeight.Black,
    )
}

@Composable
fun EmailInput(
    modifier: Modifier = Modifier,
    email: String?,
    onEmailChanged: (email: String) -> Unit,
    onNextClicked: () -> Unit,
) {
    TextField(
        modifier = modifier.testTag(Tags.TAG_INPUT_EMAIL),
        value = email ?: "",
        onValueChange = { email ->
            onEmailChanged(email)
        },
        label = { Text(stringResource(R.string.placeholder_email)) },
        singleLine = true,
        leadingIcon = {
            Icon(imageVector = Icons.Default.Email, contentDescription = null)
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
        ),
        keyboardActions = KeyboardActions(
            onNext = {
                onNextClicked()
            }
        ),
    )
}

@Composable
fun PasswordInput(
    modifier: Modifier = Modifier,
    password: String?,
    onPasswordChanged: (password: String) -> Unit,
    onDoneClicked: () -> Unit,
) {
    var isPasswordHidden by remember { mutableStateOf(true) }

    TextField(
        modifier = modifier.testTag(Tags.TAG_INPUT_PASSWORD),
        value = password ?: "",
        onValueChange = { password ->
            onPasswordChanged(password)
        },
        label = { Text(stringResource(R.string.placeholder_password)) },
        singleLine = true,
        leadingIcon = {
            Icon(imageVector = Icons.Default.Lock, contentDescription = null)
        },
        trailingIcon = {
            Icon(
                modifier = Modifier.clickable { isPasswordHidden = !isPasswordHidden }
                    .testTag(if (isPasswordHidden) Tags.TAG_PASSWORD_INVISIBLE else Tags.TAG_PASSWORD_VISIBLE),
                imageVector = if (isPasswordHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                contentDescription = if (isPasswordHidden) stringResource(R.string.password_show_password) else stringResource(
                    R.string.password_hide_password
                ),
            )
        },
        visualTransformation = if (isPasswordHidden) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Done,
            keyboardType = KeyboardType.Password,
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                onDoneClicked()
            }
        ),
    )
}

@Composable
fun Requirement(
    modifier: Modifier = Modifier,
    message: String,
    satisfied: Boolean,
) {
    val tint =
        if (satisfied) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
            alpha = 0.4f
        )

    val requirementStatus = if (satisfied) {
        stringResource(R.string.password_requirement_satisfied, message)
    } else {
        stringResource(R.string.password_requirement_needed, message)
    }

    Row(
        modifier = modifier
            .padding(6.dp)
            .semantics(mergeDescendants = true) {
                text = AnnotatedString(text = requirementStatus)
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            modifier = Modifier.size(12.dp),
            imageVector = Icons.Default.Check,
            contentDescription = null,
            tint = tint,
        )
        Spacer(modifier = Modifier.width(8.dp))

        Text(
            modifier = Modifier.clearAndSetSemantics { },
            text = message,
            fontSize = 12.sp,
            color = tint,
        )
    }
}

@Composable
fun PasswordsRequirements(
    modifier: Modifier = Modifier,
    satisfiedRequirements: List<PasswordRequirements>,
) {
    Column(
        modifier = modifier,
    ) {
        PasswordRequirements.entries.forEach { requirement ->
            Requirement(
                message = stringResource(id = requirement.label),
                satisfied = satisfiedRequirements.contains(requirement)
            )
        }
    }
}

@Composable
fun AuthenticationButton(
    modifier: Modifier = Modifier,
    authenticationMode: AuthenticationMode,
    enableAuthentication: Boolean = false,
    onAuthenticated: () -> Unit = {},
) {
    Button(
        modifier = modifier.testTag(Tags.TAG_AUTHENTICATE_BUTTON),
        onClick = { onAuthenticated() },
        enabled = enableAuthentication
    ) {
        Text(
            text = if (authenticationMode == AuthenticationMode.SIGN_IN) {
                stringResource(id = R.string.action_sign_in)
            } else {
                stringResource(id = R.string.action_sign_up)
            }
        )
    }
}

@Composable
fun ToggleAuthenticationMode(
    modifier: Modifier = Modifier,
    authenticationMode: AuthenticationMode,
    toggleAuthentication: () -> Unit = {},
) {
    Surface(
        modifier = modifier,
        shadowElevation = 8.dp,
    ) {
        TextButton(
            modifier = Modifier.testTag(Tags.TAG_AUTHENTICATE_TOGGLE),
            onClick = {
                toggleAuthentication()
            }
        ) {
            Text(
                text = if (authenticationMode == AuthenticationMode.SIGN_UP) {
                    stringResource(R.string.action_already_have_account)
                } else {
                    stringResource(R.string.action_need_account)
                }
            )
        }
    }
}


@Composable
fun AuthenticationErrorDialog(
    modifier: Modifier = Modifier,
    error: String,
    dismissError: () -> Unit,
) {

    AlertDialog(
        modifier = modifier.testTag(Tags.TAG_ERROR_ALERT),
        onDismissRequest = {
            dismissError()
        },
        confirmButton = {
            TextButton(
                onClick = { dismissError() }
            ) {
                Text(text = stringResource(R.string.error_action))
            }
        },
        title = { Text(text = stringResource(R.string.error_title), fontSize = 18.sp) },
        text = { Text(text = error) },
    )
}

@Preview
@Composable
private fun AuthenticationContentPreview() {
    AuthenticationContent(
        modifier = Modifier.fillMaxSize(),
        authenticationState = AuthenticationState(),
        handleEvent = {}
    )
}

@Preview
@Composable
private fun AuthenticationFormPreview() {
    AuthenticationForm(
        authenticationMode = AuthenticationMode.SIGN_UP,
        email = "",
        onEmailChanged = {},
        password = "",
        onPasswordChanged = {},
        onDoneClicked = {},
        satisfiedRequirements = listOf(PasswordRequirements.NUMBER),
        toggleMode = {}
    )
}

@Preview
@Composable
fun AuthenticationTitleSignInPreview() {
    AuthenticationTitle(
        authenticationMode = AuthenticationMode.SIGN_IN
    )
}

@Preview
@Composable
fun AuthenticationTitleSignUpPreview() {
    AuthenticationTitle(
        authenticationMode = AuthenticationMode.SIGN_UP
    )
}

@Preview
@Composable
private fun EmailInputPreview() {
    var email: String by remember { mutableStateOf("") }
    EmailInput(
        email = email,
        onEmailChanged = { text -> email = text },
        onNextClicked = {}
    )
}

@Preview
@Composable
private fun PasswordInputPreview() {
    var password: String by remember { mutableStateOf("") }
    PasswordInput(
        password = password,
        onPasswordChanged = { text -> password = text },
        onDoneClicked = {},
    )
}

@Preview
@Composable
private fun RequirementPreview() {
    Requirement(
        message = "This is a requirement",
        satisfied = true
    )
}

@Preview
@Composable
private fun PasswordRequirementsPreview() {
    PasswordsRequirements(
        satisfiedRequirements = listOf(PasswordRequirements.NUMBER)
    )
}

@Preview
@Composable
private fun AuthenticationButtonPreview() {
    AuthenticationButton(
        authenticationMode = AuthenticationMode.SIGN_IN,
    )
}

@Preview
@Composable
private fun ToggleAuthenticationModePreview() {
    ToggleAuthenticationMode(
        authenticationMode = AuthenticationMode.SIGN_UP
    )
}

@Preview
@Composable
private fun AuthenticationErrorPreview() {
    AuthenticationErrorDialog(
        error = "Error",
        dismissError = {}
    )
}
