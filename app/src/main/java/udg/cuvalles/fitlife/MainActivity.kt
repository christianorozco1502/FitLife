
package udg.cuvalles.fitlife

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {

                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "login"
                ) {

                    composable("login") {
                        Login(navController)
                    }

                    composable("registro") {
                        Registro(navController)
                    }

                    composable("inicio") {
                        Inicio(navController)
                    }

                    composable("gimnasios") {
                        Gimnasios(navController)
                    }

                    composable("favoritos") {
                        Favoritos(navController)
                    }

                    composable("perfil") {
                        Perfil(navController)
                    }

                    composable("resenas/{nombre}") { entrada ->

                        val nombre = entrada.arguments
                            ?.getString("nombre") ?: ""

                        Resenas(navController, nombre)
                    }

                    composable("detalle/{nombre}/{precio}/{horario}") { entrada ->

                        val nombre = entrada.arguments?.getString("nombre") ?: ""
                        val precio = entrada.arguments?.getString("precio") ?: ""
                        val horario = entrada.arguments?.getString("horario") ?: ""

                        DetalleGimnasio(
                            navController,
                            nombre,
                            precio,
                            horario
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Login(navController: NavController) {

    val context = LocalContext.current

    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "FitLife",
            fontSize = 45.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF409526)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Iniciar sesión",
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(50.dp))

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            )
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            )
        )

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = {

                if (correo.isBlank() || contrasena.isBlank()) {

                    Toast.makeText(
                        context,
                        "Completa todos los campos",
                        Toast.LENGTH_SHORT
                    ).show()

                } else if (!android.util.Patterns.EMAIL_ADDRESS
                        .matcher(correo.trim()).matches()
                ) {

                    Toast.makeText(
                        context,
                        "Ingresa un correo válido",
                        Toast.LENGTH_SHORT
                    ).show()

                } else if (
                    correo.trim().equals(
                        "usuario@fitlife.com",
                        ignoreCase = true
                    ) && contrasena == "123456"
                ) {

                    Toast.makeText(
                        context,
                        "¡Bienvenido a FitLife!",
                        Toast.LENGTH_SHORT
                    ).show()

                    navController.navigate("inicio")

                } else {

                    Toast.makeText(
                        context,
                        "Correo o contraseña incorrectos",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF409526)
            )
        ) {
            Text("Iniciar sesión")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("¿No tienes cuenta?")

        TextButton(
            onClick = {
                navController.navigate("registro")
            }
        ) {
            Text(
                text = "Crear cuenta",
                color = Color(0xFF409526)
            )
        }
    }
}
