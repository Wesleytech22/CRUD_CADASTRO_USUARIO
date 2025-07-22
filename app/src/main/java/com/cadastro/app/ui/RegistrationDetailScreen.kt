package com.cadastro.app.ui

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.automirrored.filled.ArrowBack // Importação para o ícone de seta para trás
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.cadastro.app.data.RegistrationViewModel
import com.cadastro.app.data.Screen
import com.cadastro.app.printer.SunmiPrintHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationDetailScreen(navController: NavHostController, viewModel: RegistrationViewModel, registrationId: String) {
    val context = LocalContext.current
    val registration = remember(registrationId) { viewModel.getRegistrationById(registrationId) }
    val sunmiPrintHelper = remember { SunmiPrintHelper(context) }

    DisposableEffect(Unit) {
        sunmiPrintHelper.initPrinter()
        onDispose {
            sunmiPrintHelper.deinitPrinter()
        }
    }

    if (registration == null) {
        Text("Cadastro não encontrado.", modifier = Modifier.padding(16.dp))
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalhes do Cadastro") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar para a tela anterior"
                        )
                    }
                }
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    } }) {
                        Icon(Icons.Filled.Home, contentDescription = "Menu Principal")
                    }
                    Text("MENU", style = MaterialTheme.typography.labelSmall)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = {
                        // --- Modificação AQUI: Limpa a back stack até a ListScreen antes de ir para NewRegistration ---
                        navController.navigate(Screen.NewRegistration.route) {
                            // Isso garante que, se você vier da ListScreen -> DetailScreen
                            // e depois para NewRegistration, o "voltar" após o cadastro
                            // te leve de volta para a ListScreen.
                            popUpTo(Screen.List.route) { inclusive = false } // Não inclua a List na remoção
                        }
                        // ------------------------------------------------------------------------------------------------
                    }) {
                        Icon(Icons.Filled.Add, contentDescription = "Novo Cadastro")

                    }
                    Text("NOVO CADASTRO", style = MaterialTheme.typography.labelSmall)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = {
                        val printContent = """
                            --- DADOS DO CADASTRO ---
                            Nome: ${registration.name}
                            Email: ${registration.email}
                            Telefone: ${registration.phone}
                            Endereço: ${registration.address}
                            CPF: ${registration.documentscpf}
                            RG: ${registration.documentsrg ?: "Não informado"}
                            -------------------------
                            Desenvolvedor: Wesley Rodrigues
                        """.trimIndent()
                        sunmiPrintHelper.printText(printContent)
                        Toast.makeText(context, "Comando de impressão enviado!", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Filled.Print, contentDescription = "Imprimir")
                    }
                    Text("IMPRIMIR", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Nome: ${registration.name}", style = MaterialTheme.typography.titleLarge)
            Text("Email: ${registration.email}", style = MaterialTheme.typography.bodyLarge)
            Text("Telefone: ${registration.phone}", style = MaterialTheme.typography.bodyLarge)
            Text("Endereço: ${registration.address}", style = MaterialTheme.typography.bodyLarge)
            Text("CPF: ${registration.documentscpf}", style = MaterialTheme.typography.bodyLarge)
            Text("RG: ${registration.documentsrg ?: "Não informado"}", style = MaterialTheme.typography.bodyLarge)
        }
    }
}