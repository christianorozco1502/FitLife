package udg.cuvalles.fitlife

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun Registro(navController: NavController) {

    val context = LocalContext.current

    val datos = context.getSharedPreferences(
        "FitLife", Context.MODE_PRIVATE
    )

    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(30.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "FitLife",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF409526)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Crear cuenta",
            fontSize = 25.sp
        )

        Text("Comienza tu cambio hoy")

        Spacer(modifier = Modifier.height(30.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre completo") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = correo,
            onValueChange = { correo = it },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = contrasena,
            onValueChange = { contrasena = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = confirmar,
            onValueChange = { confirmar = it },
            label = { Text("Confirmar contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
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

                } else {

                    datos.edit()
                        .putString("nombre", nombre.trim())
                        .putString("correo", correo.trim())
                        .apply()

                    Toast.makeText(
                        context,
                        "Cuenta de prueba creada correctamente",
                        Toast.LENGTH_SHORT
                    ).show()

                    navController.popBackStack()
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF409526)
            )
        ) {
            Text("Registrarse")
        }

        Spacer(modifier = Modifier.height(15.dp))

        Text("¿Ya tienes una cuenta?")

        TextButton(
            onClick = {
                navController.popBackStack()
            }
        ) {
            Text(
                text = "Iniciar sesión",
                color = Color(0xFF409526)
            )
        }
    }
}