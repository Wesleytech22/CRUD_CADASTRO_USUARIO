package com.cadastro.app.ui

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel // Importe viewModel
import androidx.navigation.NavHostController
import com.cadastro.app.data.RegistrationViewModel
import com.cadastro.app.data.Screen
import com.cadastro.app.data.RegistrationEvent // Importe RegistrationEvent
import kotlinx.coroutines.flow.collect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListScreen(navController: NavHostController, viewModel: RegistrationViewModel = viewModel()) {
    val allRegistrations by viewModel.allRegistrations.observeAsState(initial = emptyList())
    var showDeleteDialog by remember { mutableStateOf(false) }
    var registrationToDeleteId by remember { mutableStateOf<String?>(null) }
    var searchText by remember { mutableStateOf("") } // Estado para o texto de pesquisa

    val context = LocalContext.current

    // Observe os eventos do ViewModel para mensagens de sucesso/erro
    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is RegistrationEvent.Success -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is RegistrationEvent.Error -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    // Filtra a lista de registros com base no texto de pesquisa
    val filteredRegistrations = remember(allRegistrations, searchText) {
        if (searchText.isBlank()) {
            allRegistrations
        } else {
            allRegistrations.filter { registration ->
                registration.name.contains(searchText, ignoreCase = true) ||
                        registration.documentscpf.contains(searchText, ignoreCase = true)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Listagem de Cadastros") },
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
                    IconButton(onClick = { navController.navigate(Screen.NewRegistration.route) }) {
                        Icon(Icons.Filled.Add, contentDescription = "Novo Cadastro")
                    }
                    Text("Novo Cadastro", style = MaterialTheme.typography.labelSmall)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    } }) {
                        Icon(Icons.Filled.Home, contentDescription = "Menu Principal")
                    }
                    Text("Menu", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            // Campo de pesquisa
            OutlinedTextField(
                value = searchText,
                onValueChange = { searchText = it },
                label = { Text("Pesquisar por nome ou CPF") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                // Adicionado para garantir que o campo de pesquisa seja de linha única
                singleLine = true,
                maxLines = 1
            )

            if (filteredRegistrations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Nenhum cadastro encontrado.")
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(filteredRegistrations, key = { it.id }) { registration ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp)
                                .clickable { navController.navigate(Screen.RegistrationDetail.createRoute(registration.id)) }
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text("Nome: ${registration.name}", style = MaterialTheme.typography.titleMedium)
                                Text("CPF: ${registration.documentscpf}", style = MaterialTheme.typography.bodyMedium)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { navController.navigate(Screen.EditRegistration.createRoute(registration.id)) }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Editar")
                                    }
                                    IconButton(onClick = {
                                        registrationToDeleteId = registration.id
                                        showDeleteDialog = true
                                    }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Excluir")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = { Text("Confirmar Exclusão") },
                text = { Text("Deseja excluir este cadastro?") },
                confirmButton = {
                    Button(
                        onClick = {
                            registrationToDeleteId?.let { viewModel.deleteRegistration(it) }
                            showDeleteDialog = false
                            registrationToDeleteId = null
                        }
                    ) {
                        Text("Confirmar")
                    }
                },
                dismissButton = {
                    Button(onClick = { showDeleteDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}