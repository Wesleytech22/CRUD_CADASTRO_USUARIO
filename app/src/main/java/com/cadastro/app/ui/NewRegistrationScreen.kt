package com.cadastro.app.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.navigation.NavHostController
import com.cadastro.app.data.RegistrationData
import com.cadastro.app.data.RegistrationViewModel
import androidx.compose.ui.Alignment
import com.cadastro.app.data.RegistrationEvent
import com.cadastro.app.data.Screen
import kotlinx.coroutines.flow.collectLatest

import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp


@OptIn(ExperimentalMaterial3Api::class)
@Suppress("DEPRECATION")
@Composable
fun NewRegistrationScreen(navController: NavHostController, viewModel: RegistrationViewModel) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is RegistrationEvent.Success -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                    // CHANGE STARTS HERE
                    // Navigate to the Home screen after successful registration
                    navController.navigate(Screen.Home.route) {
                        // This pops up to the start destination of the graph
                        // to prevent going back to the registration screen
                        popUpTo(navController.graph.startDestinationId) {
                            inclusive = false // Keep the start destination in the back stack
                        }
                    }
                    // CHANGE ENDS HERE
                }
                is RegistrationEvent.Error -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val nameFocusRequester = remember { FocusRequester() }
    val emailFocusRequester = remember { FocusRequester() }
    val phoneFocusRequester = remember { FocusRequester() }
    val addressFocusRequester = remember { FocusRequester() }
    val cpfFocusRequester = remember { FocusRequester() }
    val rgFocusRequester = remember { FocusRequester() }

    var name by remember { mutableStateOf("") }
    var emailFullText by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var documentscpf by remember { mutableStateOf("") }
    var documentsrg by remember { mutableStateOf("") }

    var nameInputError by remember { mutableStateOf(false) }
    var phoneInputError by remember { mutableStateOf(false) }
    var cpfInputError by remember { mutableStateOf(false) }
    var rgInputError by remember { mutableStateOf(false) }

    var cpfDuplicationError by remember { mutableStateOf(false) }
    var emailDuplicationError by remember { mutableStateOf(false) }

    var submitAttempted by remember { mutableStateOf(false) }

    // Flags de erro para o Email
    var emailHasForbiddenChars by remember { mutableStateOf(false) } // Real-time: caracteres fora do permitido
    var emailBodyMissingError by remember { mutableStateOf(false) } // Only on Submit: corpo vazio @dominio
    var emailFormatStructureError by remember { mutableStateOf(false) } // Real-time: múltiplos .@_, sem letras/números, etc.
    var emailOnlySpecialCharsError by remember { mutableStateOf(false) } // NEW: apenas .@_ no email
    // NEW ERROR FLAG
    var emailMissingDotComError by remember { mutableStateOf(false) }


    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Novo Cadastro") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { newValue ->
                    name = newValue
                    nameInputError = !newValue.matches(Regex("^[a-zA-ZÀ-ÖØ-öø-ÿ\\s]*$"))
                    if (!nameInputError && name.isNotBlank()) submitAttempted = false
                },
                label = { Text("Nome Completo *") },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(nameFocusRequester),
                isError = nameInputError || (submitAttempted && name.isBlank()),
                supportingText = {
                    if (submitAttempted) {
                        if (nameInputError) {
                            Text("Não pode conter caracteres especiais ou números.")
                        } else if (name.isBlank()) {
                            Text("Campo obrigatório.")
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                singleLine = true,
                maxLines = 1
            )

            OutlinedTextField(
                value = emailFullText,
                onValueChange = { newValue ->
                    emailFullText = newValue
                    // Reset all email error flags (except duplication and submit-only flags)
                    emailHasForbiddenChars = false
                    emailFormatStructureError = false
                    emailOnlySpecialCharsError = false
                    emailBodyMissingError = false // This will be properly set on submit
                    emailMissingDotComError = false // Reset new flag

                    // --- VALIDAÇÃO DO E-MAIL EM TEMPO REAL ---

                    val forbiddenCharsRegex = Regex("[^a-zA-Z0-9.@_-]")
                    if (newValue.contains(forbiddenCharsRegex)) {
                        emailHasForbiddenChars = true
                    }

                    // Logica de verificação se consiste somente os caracteres permitidos.
                    val containsLetterOrDigit = newValue.any { it.isLetterOrDigit() }
                    if (newValue.isNotBlank() && !containsLetterOrDigit) {
                        val onlyAllowedSpecialChars = newValue.all { it == '.' || it == '@' || it == '_' || it == '-' }
                        if (onlyAllowedSpecialChars) {
                            emailOnlySpecialCharsError = true
                        }
                    }


                    // Logica de quantidade de caracteres especiais dentro do campo e-mail.
                    if (!emailHasForbiddenChars && !emailOnlySpecialCharsError) {
                        val totalDots = newValue.count { it == '.' }
                        val totalAtSigns = newValue.count { it == '@' }
                        val totalUnderscores = newValue.count { it == '_' }

                        if (totalAtSigns > 1 || totalUnderscores > 1 || totalDots > 2) {
                            emailFormatStructureError = true // Activate this specific error
                        }
                    }


                    if (newValue.endsWith("com") && !newValue.endsWith(".com")) {
                        emailMissingDotComError = true
                    }


                    if (emailFullText.isNotBlank() && !emailHasForbiddenChars && !emailFormatStructureError && !emailOnlySpecialCharsError && !emailMissingDotComError) {
                        submitAttempted = false
                    }
                },
                label = { Text("Email *") },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(emailFocusRequester),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                maxLines = 1,
                // isError: Real-time for forbidden chars, 2+ .@_, only special chars, new .com error, or on submit for others/blank/duplication
                isError = emailHasForbiddenChars || emailFormatStructureError || emailOnlySpecialCharsError || emailMissingDotComError ||
                        (submitAttempted && (emailFullText.isBlank() || emailBodyMissingError || emailDuplicationError)),
                supportingText = {
                    when {
                        emailHasForbiddenChars -> Text("O e-mail contém caracteres não permitidos (exceto '.', '@', '_', '-').", color = MaterialTheme.colorScheme.error)
                        emailOnlySpecialCharsError -> Text("Formato de e-mail inválido. O e-mail deve conter letras ou números.", color = MaterialTheme.colorScheme.error)
                        emailFormatStructureError -> Text("Formato de e-mail inválido. Favor verificar!", color = MaterialTheme.colorScheme.error)
                        // mensagem de erro para o campo e-mail.
                        emailMissingDotComError -> Text("O domínio do e-mail deve ser .com ou outro TLD válido, não apenas 'com'.", color = MaterialTheme.colorScheme.error)
                        // The following messages only appear if submitAttempted is true
                        submitAttempted -> {
                            when {
                                emailDuplicationError -> Text("Este e-mail já está cadastrado.", color = MaterialTheme.colorScheme.error)
                                emailBodyMissingError -> Text("O corpo do e-mail não pode estar vazio antes do '@'.", color = MaterialTheme.colorScheme.error)
                                emailFullText.isBlank() -> Text("Campo obrigatório.", color = MaterialTheme.colorScheme.error)
                                // Fallback for other structural issues not caught by real-time rules (e.g., domain blank, .. or __)
                                !emailHasForbiddenChars && !emailFormatStructureError && !emailOnlySpecialCharsError && !emailMissingDotComError && emailFullText.isNotBlank() -> {
                                    val atIndex = emailFullText.indexOf('@')
                                    if (atIndex != -1) {
                                        val domainPart = emailFullText.substring(atIndex + 1)
                                        if (domainPart.isBlank() || domainPart.startsWith('.') || domainPart.startsWith('-') || domainPart.endsWith('.') || domainPart.endsWith('-') ||
                                            emailFullText.contains("..") || emailFullText.contains("__") || emailFullText.contains(".-") || emailFullText.contains("-.")
                                        ) {
                                            Text("Formato de e-mail inválido. Verifique a estrutura do domínio.", color = MaterialTheme.colorScheme.error)
                                        }
                                    } else if (emailFullText.isNotBlank() && !emailFullText.contains("@")) { // No @
                                        Text("Formato de e-mail inválido. O e-mail deve conter '@'.", color = MaterialTheme.colorScheme.error)
                                    }

                                }
                            }
                        }
                    }
                }
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { newValue ->
                    val filteredValue = newValue.filter { it.isDigit() }
                    phone = filteredValue
                    phoneInputError = filteredValue.length > 11
                    if (!phoneInputError && phone.isNotBlank() && phone.length >= 10) submitAttempted = false
                },
                label = { Text("Telefone *") },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(phoneFocusRequester),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = PhoneVisualTransformation(),
                maxLines = 1,
                singleLine = true,
                isError = phoneInputError || (submitAttempted && (phone.isNotBlank() && phone.length < 10 || phone.isBlank())),
                supportingText = {
                    if (submitAttempted) {
                        when {
                            phoneInputError -> Text("Apenas números são permitidos e máximo de 11 dígitos.")
                            phone.length < 10 && phone.isNotBlank() -> Text("Telefone incompleto (mín. 10 dígitos).")
                            phone.isBlank() -> Text("Campo obrigatório.")
                        }
                    }
                }
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Endereço (Opcional)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(addressFocusRequester),
                isError = false,
                supportingText = {}
            )

            OutlinedTextField(
                value = documentscpf,
                onValueChange = { newValue ->
                    cpfDuplicationError = false
                    val filteredValue = newValue.filter { it.isDigit() }
                    if (filteredValue.length <= 11) {
                        documentscpf = filteredValue
                        cpfInputError = false
                    } else {
                        cpfInputError = true
                    }
                    if (!cpfInputError && documentscpf.isNotBlank() && documentscpf.length == 11) submitAttempted = false
                },
                label = { Text("CPF *") },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(cpfFocusRequester),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = CpfRgVisualTransformation(isCpf = true),
                maxLines = 1,
                singleLine = true,
                isError = cpfInputError || (submitAttempted && (documentscpf.isNotBlank() && documentscpf.length != 11 || documentscpf.isBlank() || cpfDuplicationError)),
                supportingText = {
                    if (submitAttempted) {
                        when {
                            cpfDuplicationError -> Text("Este CPF já está cadastrado.", color = MaterialTheme.colorScheme.error)
                            cpfInputError -> Text("Apenas números são permitidos ou limite de 11 dígitos excedido.", color = MaterialTheme.colorScheme.error)
                            documentscpf.isBlank() -> Text("Campo obrigatório.")
                        }
                    }
                }
            )

            OutlinedTextField(
                value = documentsrg,
                onValueChange = { newValue ->
                    val filteredValue = newValue.filter { it.isDigit() }
                    if (filteredValue.length <= 9) {
                        documentsrg = filteredValue
                        rgInputError = false
                    } else {
                        rgInputError = true
                    }
                    if (!rgInputError && documentsrg.isNotBlank() && documentsrg.length in 8..9) submitAttempted = false
                },
                label = { Text("RG (Opcional)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(rgFocusRequester),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = CpfRgVisualTransformation(isCpf = false),
                maxLines = 1,
                singleLine = true,
                isError = rgInputError || (submitAttempted && documentsrg.isNotBlank() && documentsrg.length !in 8..9),
                supportingText = {
                    if (submitAttempted) {
                        when {
                            rgInputError -> Text("Apenas números são permitidos e máximo de 9 dígitos.", color = MaterialTheme.colorScheme.error)
                            documentsrg.isNotBlank() && documentsrg.length !in 8..9 -> Text("RG deve ter 8 ou 9 dígitos.", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        submitAttempted = true // Activates error messages for other fields

                        // --- Re-validate all fields for submission ---

                        // Name Validation
                        nameInputError = !name.matches(Regex("^[a-zA-ZÀ-ÖØ-öø-ÿ\\s]+$")) || name.isBlank()

                        // --- EMAIL FULL VALIDATION FOR SUBMISSION ---
                        // Re-evaluate all real-time flags for consistency on submit, plus submit-only flags.
                        emailHasForbiddenChars = false
                        emailFormatStructureError = false
                        emailOnlySpecialCharsError = false
                        emailBodyMissingError = false
                        emailMissingDotComError = false // Reset new flag for submission validation

                        // 1. Check for forbidden characters
                        val forbiddenCharsRegex = Regex("[^a-zA-Z0-9.@_-]")
                        if (emailFullText.contains(forbiddenCharsRegex)) {
                            emailHasForbiddenChars = true
                        }

                        // 2. Check if email consists ONLY of allowed special characters (., @, _) and no letters/numbers
                        val containsLetterOrDigit = emailFullText.any { it.isLetterOrDigit() }
                        if (emailFullText.isNotBlank() && !containsLetterOrDigit) {
                            val onlyAllowedSpecialChars = emailFullText.all { it == '.' || it == '@' || it == '_' || it == '-' }
                            if (onlyAllowedSpecialChars) {
                                emailOnlySpecialCharsError = true
                            }
                        }

                        // 3. Check for 2+ '@', 2+ '_', or 3+ '.'
                        val totalDots = emailFullText.count { it == '.' }
                        val totalAtSigns = emailFullText.count { it == '@' }
                        val totalUnderscores = emailFullText.count { it == '_' }

                        if (totalAtSigns > 1 || totalUnderscores > 1 || totalDots > 2) {
                            emailFormatStructureError = true
                        }

                        // NEW SUBMISSION VALIDATION: Check for ".com" without a preceding dot
                        if (emailFullText.endsWith("com") && !emailFullText.endsWith(".com")) {
                            emailMissingDotComError = true
                        }


                        // 4. Structural validation (empty body, empty domain, invalid sequences, etc.)
                        val atIndex = emailFullText.indexOf('@')

                        if (atIndex == -1 && emailFullText.isNotBlank()) { // No @ but has text, and not just special chars
                            emailFormatStructureError = true
                        } else if (atIndex != -1) {
                            val userPart = emailFullText.substring(0, atIndex)
                            val domainPartTyped = emailFullText.substring(atIndex + 1)

                            if (userPart.isBlank() && domainPartTyped.isNotBlank()) {
                                emailBodyMissingError = true
                            }
                            if (domainPartTyped.isBlank() || domainPartTyped.startsWith('.') || domainPartTyped.startsWith('-') || domainPartTyped.endsWith('.') || domainPartTyped.endsWith('-')) {
                                emailFormatStructureError = true
                            }
                            if (emailFullText.contains("..") || emailFullText.contains("__") || emailFullText.contains(".-") || emailFullText.contains("-.")) {
                                emailFormatStructureError = true
                            }
                            if (userPart.startsWith('.') || userPart.startsWith('_') || userPart.endsWith('.') || userPart.endsWith('_')) {
                                emailFormatStructureError = true
                            }
                        }
                        // --- END OF EMAIL FULL VALIDATION ---

                        // Phone, CPF, RG Validation
                        phoneInputError = phone.length < 10 || !phone.all { it.isDigit() } || phone.isBlank()
                        cpfInputError = documentscpf.length != 11 || !documentscpf.all { it.isDigit() } || documentscpf.isBlank()
                        rgInputError = documentsrg.isNotBlank() && (documentsrg.length !in 8..9 || !documentsrg.all { it.isDigit() })

                        // CPF Duplication Validation
                        var hasDuplicationError = false
                        if (!cpfInputError && documentscpf.isNotBlank()) {
                            cpfDuplicationError = viewModel.isCpfRegistered(documentscpf)
                            if (cpfDuplicationError) hasDuplicationError = true
                        }

                        // Email Duplication Validation (only if email has no real-time format errors and is not blank)
                        if (emailFullText.isNotBlank() && !emailHasForbiddenChars && !emailBodyMissingError && !emailFormatStructureError && !emailOnlySpecialCharsError && !emailMissingDotComError) {
                            emailDuplicationError = viewModel.isEmailRegistered(emailFullText)
                            if (emailDuplicationError) hasDuplicationError = true
                        }

                        // Calculate if any mandatory field is invalid
                        val isAnyMandatoryFieldInvalid = nameInputError || phoneInputError || cpfInputError || rgInputError ||
                                emailFullText.isBlank() || emailHasForbiddenChars || emailBodyMissingError || emailFormatStructureError || emailOnlySpecialCharsError || emailMissingDotComError || hasDuplicationError

                        if (isAnyMandatoryFieldInvalid) {
                            Toast.makeText(context, "Por favor, preencha e corrija os campos obrigatórios.", Toast.LENGTH_LONG).show()

                            // Logica para focar o primeiro campo sem preenchimento
                            when {
                                name.isBlank() || nameInputError -> nameFocusRequester.requestFocus()
                                emailFullText.isBlank() || emailHasForbiddenChars || emailBodyMissingError || emailFormatStructureError || emailOnlySpecialCharsError || emailMissingDotComError || emailDuplicationError -> emailFocusRequester.requestFocus()
                                phone.isBlank() || phoneInputError -> phoneFocusRequester.requestFocus()
                                documentscpf.isBlank() || cpfInputError || cpfDuplicationError -> cpfFocusRequester.requestFocus()
                                rgInputError -> rgFocusRequester.requestFocus()
                            }
                        }
                        else {
                            val newRegistration = RegistrationData(
                                id = "",
                                name = name,
                                email = emailFullText,
                                phone = phone,
                                address = address,
                                documentscpf = documentscpf,
                                documentsrg = if (documentsrg.isBlank()) null else documentsrg
                            )
                            viewModel.addRegistration(newRegistration)
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cadastrar")
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors()
                ) {
                    Text("Voltar")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}