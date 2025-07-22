package com.cadastro.app.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.cadastro.app.data.RegistrationEvent
import com.cadastro.app.data.RegistrationViewModel
import kotlinx.coroutines.flow.collectLatest


@OptIn(ExperimentalMaterial3Api::class)
@Suppress("DEPRECATION") // Para TextFieldValue
@Composable
fun EditRegistrationScreen(navController: NavHostController, viewModel: RegistrationViewModel, registrationId: String) {
    val context = LocalContext.current

    // Observe o registro usando observeAsState para que a UI reaja a mudanças
    val registrationData = viewModel.getRegistrationById(registrationId)

    // Estados para os campos do formulário
    var name by remember(registrationData) { mutableStateOf(registrationData?.name ?: "") }
    // Inicializar TextFieldValue com o email do registro
    var emailTextFieldValue by remember(registrationData) { mutableStateOf(TextFieldValue(registrationData?.email ?: "")) }
    var phone by remember(registrationData) { mutableStateOf(registrationData?.phone?.filter { it.isDigit() } ?: "") }
    var address by remember(registrationData) { mutableStateOf(registrationData?.address ?: "") }
    var documentscpf by remember(registrationData) { mutableStateOf(registrationData?.documentscpf?.filter { it.isDigit() } ?: "") }
    var documentsrg by remember(registrationData) { mutableStateOf(registrationData?.documentsrg?.filter { it.isDigit() } ?: "") }

    // Estados de erro para os campos
    var nameInputError by remember { mutableStateOf(false) }
    var emailInputError by remember { mutableStateOf(false) }
    var phoneInputError by remember { mutableStateOf(false) }
    var cpfInputError by remember { mutableStateOf(false) }
    var rgInputError by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    // --- Lógica de Observação de Eventos do ViewModel (TOASTS) ---
    LaunchedEffect(Unit) {
        viewModel.eventFlow.collectLatest { event ->
            when (event) {
                is RegistrationEvent.Success -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                    navController.popBackStack() // Volta após o sucesso da atualização
                }
                is RegistrationEvent.Error -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    // --- FIM da Lógica de Observação de Eventos ---

    // Exibir mensagem se o registro não for encontrado (após a inicialização)
    if (registrationData == null) {
        // Você pode mostrar um CircularProgressIndicator ou uma mensagem de carregamento aqui
        // antes de decidir que não foi encontrado.
        // Para simplificar, vou mostrar um texto e voltar.
        LaunchedEffect(Unit) {
            Toast.makeText(context, "Cadastro não encontrado.", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }
        return // Impede que o resto da tela seja renderizado
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Editar Cadastro") },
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
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { newValue ->
                    if (newValue.matches(Regex("^[a-zA-ZÀ-ÖØ-öø-ÿ\\s]*$"))) {
                        name = newValue
                        nameInputError = false
                    } else {
                        nameInputError = true
                    }
                },
                label = { Text("Nome Completo *") },
                modifier = Modifier.fillMaxWidth(),
                isError = nameInputError || name.isBlank(),
                supportingText = {
                    if (nameInputError) {
                        Text("Não pode conter caracteres especiais ou números.")
                    } else if (name.isBlank()) {
                        Text("Campo obrigatório.")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                singleLine = true,
                maxLines = 1
            )

            OutlinedTextField(
                value = emailTextFieldValue,
                onValueChange = { newValue ->
                    emailTextFieldValue = newValue
                    // A validação de erro mais complexa será feita no clique do botão Salvar
                    // mas podemos manter uma validação básica em tempo real para feedback visual.
                    val text = newValue.text
                    emailInputError = text.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(text).matches()
                },
                label = { Text("Email *") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                maxLines = 1,
                isError = emailInputError || emailTextFieldValue.text.isBlank(),
                supportingText = {
                    when {
                        emailTextFieldValue.text.isBlank() -> Text("Campo obrigatório.")
                        emailInputError -> Text("Formato de e-mail inválido.")
                    }
                }
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { newValue ->
                    val filteredValue = newValue.filter { it.isDigit() }
                    if (filteredValue.length <= 11) {
                        phone = filteredValue
                        phoneInputError = false // Resetar erro ao digitar
                    } else {
                        phoneInputError = true // Pode ser um erro de max length
                    }
                },
                label = { Text("Telefone *") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = PhoneVisualTransformation(),
                maxLines = 1,
                singleLine = true,
                isError = phoneInputError || (phone.isNotBlank() && phone.length < 10) || phone.isBlank(),
                supportingText = {
                    when {
                        phone.isBlank() -> Text("Campo obrigatório.")
                        phoneInputError -> Text("Telefone inválido.")
                        phone.length < 10 -> Text("Telefone incompleto (mín. 10 dígitos).")
                    }
                }
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Endereço (Opcional)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                maxLines = 1
            )

            OutlinedTextField(
                value = documentscpf,
                onValueChange = { newValue ->
                    val filteredValue = newValue.filter { it.isDigit() }
                    if (filteredValue.length <= 11) {
                        documentscpf = filteredValue
                        cpfInputError = false // Resetar erro ao digitar
                    } else {
                        cpfInputError = true // Pode ser um erro de max length
                    }
                },
                label = { Text("CPF *") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = CpfRgVisualTransformation(isCpf = true),
                maxLines = 1,
                singleLine = true,
                isError = cpfInputError || (documentscpf.isNotBlank() && documentscpf.length != 11) || documentscpf.isBlank(),
                supportingText = {
                    when {
                        documentscpf.isBlank() -> Text("Campo obrigatório.")
                        cpfInputError -> Text("CPF inválido.")
                        documentscpf.length != 11 -> Text("CPF deve ter 11 dígitos.")
                    }
                }
            )

            OutlinedTextField(
                value = documentsrg,
                onValueChange = { newValue ->
                    val filteredValue = newValue.filter { it.isDigit() }
                    if (filteredValue.length <= 9) {
                        documentsrg = filteredValue
                        rgInputError = false // Resetar erro ao digitar
                    } else {
                        rgInputError = true // Pode ser um erro de max length
                    }
                },
                label = { Text("RG (Opcional)") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = CpfRgVisualTransformation(isCpf = false),
                maxLines = 1,
                singleLine = true,
                isError = rgInputError || (documentsrg.isNotBlank() && documentsrg.length !in 8..9),
                supportingText = {
                    when {
                        rgInputError -> Text("RG inválido.")
                        documentsrg.isNotBlank() && documentsrg.length !in 8..9 -> Text("RG deve ter 8 ou 9 dígitos.")
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Button(
                    onClick = { navController.popBackStack() },
                    colors = ButtonDefaults.outlinedButtonColors()
                ) {
                    Text("VOLTAR")
                }

                Button(
                    onClick = {
                        // --- Realizar todas as validações finais antes de salvar ---
                        nameInputError = !name.matches(Regex("^[a-zA-ZÀ-ÖØ-öø-ÿ\\s]+$")) || name.isBlank()

                        // Validação de email mais robusta para o submit
                        val emailText = emailTextFieldValue.text
                        emailInputError = emailText.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(emailText).matches()

                        phoneInputError = phone.isBlank() || phone.length < 10 || !phone.all { it.isDigit() }
                        cpfInputError = documentscpf.isBlank() || documentscpf.length != 11 || !documentscpf.all { it.isDigit() }
                        rgInputError = documentsrg.isNotBlank() && (documentsrg.length !in 8..9 || !documentsrg.all { it.isDigit() })

                        val isAnyFieldInvalid = nameInputError || emailInputError || phoneInputError || cpfInputError || rgInputError

                        if (isAnyFieldInvalid) {
                            Toast.makeText(context, "Por favor, preencha e corrija os campos obrigatórios.", Toast.LENGTH_LONG).show()
                        } else {
                            val updatedRegistration = registrationData.copy(
                                name = name,
                                email = emailTextFieldValue.text,
                                phone = phone,
                                address = address,
                                documentscpf = documentscpf,
                                documentsrg = if (documentsrg.isBlank()) null else documentsrg
                            )
                            viewModel.updateRegistration(updatedRegistration)
                            // REMOVIDO: Toast.makeText(context, "Cadastro atualizado!", Toast.LENGTH_SHORT).show()
                            // REMOVIDO: navController.popBackStack()
                            // A navegação e o Toast de sucesso agora são acionados pelo LaunchedEffect que observa o eventFlow do ViewModel
                        }
                    }
                ) {
                    Text("Salvar Alterações")
                }
            }
        }
    }
}