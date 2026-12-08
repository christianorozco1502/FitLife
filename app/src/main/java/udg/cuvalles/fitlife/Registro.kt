package udg.cuvalles.fitlife

import android.widget.Toast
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun Registro(navController: NavController) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    var registrando by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(20.dp))

        Image(
            painter = painterResource(
                id = R.drawable.logo_fitlife
            ),
            contentDescription = "Logotipo de FitLife",
            modifier = Modifier.size(160.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "Crear cuenta",
            fontSize = 25.sp
        )

        Text("Comienza tu cambio hoy")

        Spacer(modifier = Modifier.height(25.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre completo") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !registrando
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !registrando,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !registrando,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = confirmar,
            onValueChange = { confirmar = it },
            label = { Text("Confirmar contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = !registrando,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password
            )
        )

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = {

                if (nombre.isBlank() || correo.isBlank() ||
                    contrasena.isBlank() || confirmar.isBlank()
                ) {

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

                } else if (contrasena.length < 6) {

                    Toast.makeText(
                        context,
                        "La contraseña debe tener mínimo 6 caracteres",
                        Toast.LENGTH_SHORT
                    ).show()

                } else if (contrasena != confirmar) {

                    Toast.makeText(
                        context,
                        "Las contraseñas no coinciden",
                        Toast.LENGTH_SHORT
                    ).show()

                } else if (Usuarios.existeUsuario(context, correo)) {

                    Toast.makeText(
                        context,
                        "Este correo ya está registrado",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    val nombreRegistro = nombre.trim()
                    val correoRegistro = correo.trim()
                    val contrasenaRegistro = contrasena

                    registrando = true

                    scope.launch {

                        try {

                            val registrado = withContext(Dispatchers.IO) {

                                Usuarios.registrar(
                                    context,
                                    nombreRegistro,
                                    correoRegistro,
                                    contrasenaRegistro
                                )
                            }

                            if (registrado) {

                                Toast.makeText(
                                    context,
                                    "Cuenta creada correctamente",
                                    Toast.LENGTH_SHORT
                                ).show()

                                navController.popBackStack()

                            } else {

                                Toast.makeText(
                                    context,
                                    "Este correo ya está registrado",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                        } catch (e: kotlinx.coroutines.CancellationException) {

                            throw e

                        } catch (e: Exception) {

                            Toast.makeText(
                                context,
                                "No se pudo crear la cuenta",
                                Toast.LENGTH_SHORT
                            ).show()

                        } finally {

                            registrando = false
                        }
                    }
                }
            },
            enabled = !registrando,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF409526)
            )
        ) {

            if (registrando) {
                Text("Creando cuenta...")
            } else {
                Text("Registrarse")
            }
        }

        Spacer(modifier = Modifier.height(15.dp))

        Text("¿Ya tienes una cuenta?")

        TextButton(
            onClick = {
                navController.popBackStack()
            },
            enabled = !registrando
        ) {
            Text(
                text = "Iniciar sesión",
                color = Color(0xFF409526)
            )
        }
    }
}
