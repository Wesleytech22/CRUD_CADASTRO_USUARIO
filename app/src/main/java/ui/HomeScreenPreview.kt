//package com.cadastro.app.ui
//
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxSize
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.material3.Button
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.tooling.preview.Preview
//import androidx.compose.ui.unit.dp
//import androidx.navigation.NavController
//import androidx.navigation.compose.rememberNavController
//import com.cadastro.app.data.Screen
//import com.cadastro.app.ui.theme.AppTheme
//
//@Composable
//fun HomeScreen(
//    navController: NavController,
//    modifier: Modifier = Modifier // <--- ADD THIS LINE
//) {
//    Column(
//        modifier = modifier // <--- APPLY THE PASSED MODIFIER HERE
//            .fillMaxSize()
//            .padding(16.dp),
//        verticalArrangement = Arrangement.Center,
//        horizontalAlignment = Alignment.CenterHorizontally
//    ) {
//        Text(
//            text = "Bem-vindo ao App de Cadastro!",
//            style = MaterialTheme.typography.headlineMedium,
//            textAlign = androidx.compose.ui.text.style.TextAlign.Center
//        )
//        Spacer(modifier = Modifier.height(32.dp))
//        Button(onClick = { navController.navigate(Screen.NewRegistration.route) }) {
//            Text("Novo Cadastro")
//        }
//        Spacer(modifier = Modifier.height(16.dp))
//        Button(onClick = { navController.navigate(Screen.List.route) }) {
//            Text("Ver Cadastros")
//        }
//    }
//}
//
//@Preview(showBackground = true)
//@Composable
//fun HomeScreenPreview() {
//    AppTheme {
//        // No need to pass 'modifier' here if you're not adding specific preview modifiers
//        HomeScreen(navController = rememberNavController())
//    }
//}