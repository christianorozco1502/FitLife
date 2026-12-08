
package udg.cuvalles.fitlife

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.CancellationException

@Composable
fun Perfil(navController: NavController) {

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val verde = Color(0xFF409526)
    val verdeClaro = Color(0xFFE2F5D8)

    val datos = context.getSharedPreferences("FitLife", Context.MODE_PRIVATE)
    val correo = datos.getString("correo", "") ?: ""
    val cuentaDemo = correo == "usuario@fitlife.com"

    var nombre by remember {
        mutableStateOf(datos.getString("nombre", "Usuario") ?: "Usuario")
    }

    var seccion by remember { mutableStateOf("perfil") }
    var nuevoNombre by remember { mutableStateOf(nombre) }
    var actual by remember { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var confirmar by remember { mutableStateOf("") }
    var mostrar by remember { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }

    val scroll = rememberScrollState()

    LaunchedEffect(seccion) {
        scroll.scrollTo(0)
    }

    val iniciales = nombre.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.take(1).uppercase() }
        .ifBlank { "U" }

    val gimnasios = remember { listaGimnasios() }

    val favoritos = context.getSharedPreferences(
        "Favoritos_$correo", Context.MODE_PRIVATE
    )

    var cantidadFavoritos by remember(correo) {
        mutableStateOf(gimnasios.count {
            correo.isNotBlank() && favoritos.getBoolean(it.nombre, false)
        })
    }

    DisposableEffect(favoritos) {
        val listener = android.content.SharedPreferences
            .OnSharedPreferenceChangeListener { _, _ ->
                cantidadFavoritos = gimnasios.count {
                    correo.isNotBlank() && favoritos.getBoolean(it.nombre, false)
                }
            }

        favoritos.registerOnSharedPreferenceChangeListener(listener)
        onDispose {
            favoritos.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    val cambios = observarResenas()

    val cantidadResenas = remember(correo, cambios) {
        gimnasios.sumOf { gimnasio ->
            DatosResenas.obtener(context, gimnasio.nombre)
                .count { correo.isNotBlank() && it.correo == correo }
        }
    }

    fun mensaje(texto: String) {
        Toast.makeText(context, texto, Toast.LENGTH_SHORT).show()
    }

    fun abrirEditor(destino: String) {
        when {
            cuentaDemo -> mensaje("Registra una cuenta personal para editar el perfil")
            correo.isBlank() || !datos.getBoolean("sesionActiva", false) ->
                mensaje("Cierra sesión e inicia sesión nuevamente")
            else -> {
                nuevoNombre = nombre
                actual = ""
                nueva = ""
                confirmar = ""
                mostrar = false
                seccion = destino
            }
        }
    }

    fun guardar(
        operacion: () -> Boolean,
        exito: String,
        error: String,
        alGuardar: () -> Unit
    ) {
        guardando = true

        scope.launch {
            try {
                val correcto = withContext(Dispatchers.IO) {
                    operacion()
                }

                if (correcto) {
                    alGuardar()
                    actual = ""
                    nueva = ""
                    confirmar = ""
                    mostrar = false
                    seccion = "perfil"
                    mensaje(exito)
                } else {
                    mensaje(error)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mensaje("No se pudieron guardar los cambios")
            } finally {
                guardando = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(scroll)
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {

        Spacer(Modifier.height(20.dp))

        Text(
            text = when (seccion) {
                "nombre" -> "Editar nombre"
                "contrasena" -> "Cambiar contraseña"
                else -> "Mi perfil"
            },
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = verde
        )

        when (seccion) {

            "nombre" -> {

                Text("Escribe tu nuevo nombre completo.")

                OutlinedTextField(
                    value = nuevoNombre,
                    onValueChange = {
                        if (it.length <= 80) nuevoNombre = it
                    },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        val nombreIngresado = nuevoNombre.trim()

                        if (nombreIngresado.length < 2) {
                            mensaje("Ingresa un nombre válido")
                        } else {
                            guardar(
                                operacion = {
                                    Usuarios.actualizarNombre(context, nombreIngresado)
                                },
                                exito = "Nombre actualizado correctamente",
                                error = "No se pudo actualizar el nombre",
                                alGuardar = { nombre = nombreIngresado }
                            )
                        }
                    },
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = verde)
                ) {
                    Text(if (guardando) "Guardando..." else "Guardar cambios")
                }
            }

            "contrasena" -> {

                Text("La nueva contraseña debe tener al menos 6 caracteres.")

                CampoContrasenaPerfil(
                    actual, "Contraseña actual", mostrar, !guardando
                ) { actual = it }

                CampoContrasenaPerfil(
                    nueva, "Nueva contraseña", mostrar, !guardando
                ) { nueva = it }

                CampoContrasenaPerfil(
                    confirmar, "Confirmar contraseña", mostrar, !guardando
                ) { confirmar = it }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = mostrar,
                        onCheckedChange = { mostrar = it },
                        enabled = !guardando
                    )
                    Text("Mostrar contraseñas")
                }

                Button(
                    onClick = {
                        val error = when {
                            actual.isBlank() || nueva.isBlank() || confirmar.isBlank() ->
                                "Completa todos los campos"
                            nueva.length < 6 ->
                                "Utiliza al menos 6 caracteres"
                            nueva != confirmar ->
                                "Las contraseñas no coinciden"
                            actual == nueva ->
                                "Utiliza una contraseña diferente"
                            else -> null
                        }

                        if (error != null) {
                            mensaje(error)
                        } else {
                            val anterior = actual
                            val siguiente = nueva

                            guardar(
                                operacion = {
                                    Usuarios.cambiarContrasena(context, anterior, siguiente)
                                },
                                exito = "Contraseña actualizada correctamente",
                                error = "Contraseña actual incorrecta o error al guardar",
                                alGuardar = {}
                            )
                        }
                    },
                    enabled = !guardando,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = verde)
                ) {
                    Text(if (guardando) "Guardando..." else "Guardar contraseña")
                }
            }

            else -> {

                Surface(
                    modifier = Modifier.size(100.dp),
                    shape = CircleShape,
                    color = verde
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            iniciales,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                Text(nombre, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                Text(correo, color = Color.Gray, fontSize = 14.sp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EstadisticaPerfil(cantidadFavoritos, "Favoritos", Modifier.weight(1f))
                    EstadisticaPerfil(cantidadResenas, "Mis reseñas", Modifier.weight(1f))
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = verdeClaro)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Información personal",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text("Nombre completo", fontWeight = FontWeight.Bold)
                        Text(nombre)

                        HorizontalDivider()

                        Text("Correo electrónico", fontWeight = FontWeight.Bold)
                        Text(correo)

                        Text(
                            if (cuentaDemo) "Cuenta de demostración" else "Cuenta registrada",
                            color = verde,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    "Configuración de la cuenta",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Button(
                    onClick = { abrirEditor("nombre") },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = verde)
                ) {
                    Text("Editar nombre")
                }

                OutlinedButton(
                    onClick = { abrirEditor("contrasena") },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("Cambiar contraseña", color = verde)
                }

                OutlinedButton(
                    onClick = { navController.navigate("favoritos") },
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("Mis gimnasios favoritos", color = verde)
                }
            }
        }

        OutlinedButton(
            onClick = {
                if (seccion == "perfil") {
                    navController.popBackStack()
                } else {
                    actual = ""
                    nueva = ""
                    confirmar = ""
                    mostrar = false
                    seccion = "perfil"
                }
            },
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (seccion == "perfil") "Regresar" else "Cancelar")
        }

        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun EstadisticaPerfil(
    cantidad: Int,
    titulo: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE2F5D8))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                cantidad.toString(),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF409526)
            )
            Text(titulo, color = Color(0xFF263D20))
        }
    }
}

@Composable
fun CampoContrasenaPerfil(
    valor: String,
    etiqueta: String,
    mostrar: Boolean,
    habilitado: Boolean,
    alCambiar: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        modifier = Modifier.fillMaxWidth(),
        enabled = habilitado,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        visualTransformation = if (mostrar) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        }
    )
}
