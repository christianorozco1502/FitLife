package udg.cuvalles.fitlife

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException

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

                    composable("comparador") {
                        Comparador(navController)
                    }

                    composable("resenas/{nombre}") { entrada ->

                        val nombre = entrada.arguments
                            ?.getString("nombre") ?: ""

                        Resenas(navController, nombre)
                    }

                    composable(
                        "detalle/{nombre}/{precio}/{horario}"
                    ) { entrada ->

                        val nombre = entrada.arguments
                            ?.getString("nombre") ?: ""

                        val precio = entrada.arguments
                            ?.getString("precio") ?: ""

                        val horario = entrada.arguments
                            ?.getString("horario") ?: ""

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
    val scope = rememberCoroutineScope()

    var correo by remember {
        mutableStateOf("")
    }

    var contrasena by remember {
        mutableStateOf("")
    }

    var iniciandoSesion by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Image(
            painter = painterResource(
                id = R.drawable.logo_fitlife
            ),
            contentDescription = "Logotipo de FitLife",
            modifier = Modifier.size(200.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "Iniciar sesión",
            fontSize = 22.sp
        )

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = correo,
            onValueChange = {
                correo = it
            },
            label = {
                Text("Correo electrónico")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !iniciandoSesion,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            )
        )

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = contrasena,
            onValueChange = {
                contrasena = it
            },
            label = {
                Text("Contraseña")
            },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !iniciandoSesion,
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

                } else if (
                    !android.util.Patterns.EMAIL_ADDRESS
                        .matcher(correo.trim()).matches()
                ) {

                    Toast.makeText(
                        context,
                        "Ingresa un correo válido",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    val correoIngresado = correo.trim()
                    val contrasenaIngresada = contrasena

                    iniciandoSesion = true

                    scope.launch {

                        try {

                            val accesoCorrecto =
                                withContext(Dispatchers.IO) {

                                    Usuarios.iniciarSesion(
                                        context,
                                        correoIngresado,
                                        contrasenaIngresada
                                    )
                                }

                            if (accesoCorrecto) {

                                Toast.makeText(
                                    context,
                                    "¡Bienvenido a FitLife!",
                                    Toast.LENGTH_SHORT
                                ).show()

                                contrasena = ""

                                navController.navigate("inicio") {

                                    popUpTo("login") {
                                        inclusive = true
                                    }

                                    launchSingleTop = true
                                }

                            } else {

                                Toast.makeText(
                                    context,
                                    "Correo o contraseña incorrectos",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                        } catch (e: CancellationException) {

                            throw e

                        } catch (e: Exception) {

                            Toast.makeText(
                                context,
                                "No se pudo iniciar sesión",
                                Toast.LENGTH_SHORT
                            ).show()

                        } finally {

                            iniciandoSesion = false
                        }
                    }
                }
            },
            enabled = !iniciandoSesion,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF409526)
            )
        ) {

            if (iniciandoSesion) {
                Text("Iniciando sesión...")
            } else {
                Text("Iniciar sesión")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text("¿No tienes cuenta?")

        TextButton(
            onClick = {
                navController.navigate("registro")
            },
            enabled = !iniciandoSesion
        ) {

            Text(
                text = "Crear cuenta",
                color = Color(0xFF409526)
            )
        }
    }
}
