
package udg.cuvalles.fitlife

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun Resenas(
    navController: NavController,
    nombre: String
) {

    val context = LocalContext.current
    val verde = Color(0xFF409526)

    val sesion = context.getSharedPreferences(
        "FitLife", Context.MODE_PRIVATE
    )

    val correoUsuario = sesion.getString("correo", "") ?: ""
    val nombreUsuario = sesion.getString("nombre", "Usuario") ?: "Usuario"

    val cambios = observarResenas()

    val resenas = remember(nombre, cambios) {
        DatosResenas.obtener(context, nombre)
    }

    val resenaPropia = resenas.find {
        it.correo == correoUsuario
    }

    var estrellas by remember(nombre, correoUsuario) {
        mutableStateOf(resenaPropia?.estrellas ?: 0)
    }

    var comentario by remember(nombre, correoUsuario) {
        mutableStateOf(resenaPropia?.comentario ?: "")
    }

    var confirmarEliminar by remember {
        mutableStateOf(false)
    }

    val promedio = if (resenas.isEmpty()) {
        0.0
    } else {
        resenas.map { it.estrellas }.average()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Reseñas",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = verde
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFA2E87F)
            )
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = nombre,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = DatosResenas.textoPromedio(promedio),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = verde
                )

                Text("${resenas.size} reseñas")
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        if (correoUsuario.isNotBlank()) {

            Text(
                text = if (resenaPropia == null) {
                    "Escribe tu reseña"
                } else {
                    "Editar tu reseña"
                },
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text("¿Cómo calificas este gimnasio?")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                for (numero in 1..5) {

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(55.dp)
                            .semantics {
                                contentDescription =
                                    "Calificar con $numero estrellas"
                            }
                            .clickable {
                                estrellas = numero
                            },
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = if (numero <= estrellas) {
                                "★"
                            } else {
                                "☆"
                            },
                            fontSize = 38.sp,
                            color = Color(0xFFFFB300)
                        )
                    }
                }
            }

            Text(
                text = when (estrellas) {
                    1 -> "Muy malo"
                    2 -> "Malo"
                    3 -> "Regular"
                    4 -> "Bueno"
                    5 -> "Excelente"
                    else -> "Selecciona una calificación"
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = comentario,
                onValueChange = {
                    if (it.length <= 500) {
                        comentario = it
                    }
                },
                label = {
                    Text("Cuéntanos tu experiencia")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                maxLines = 5
            )

            Text(
                text = "${comentario.length}/500 caracteres",
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(15.dp))

            Button(
                onClick = {

                    DatosResenas.guardar(
                        context,
                        nombre,
                        ResenaUsuario(
                            correo = correoUsuario,
                            usuario = nombreUsuario,
                            estrellas = estrellas,
                            comentario = comentario.trim()
                        )
                    )

                    Toast.makeText(
                        context,
                        "Reseña guardada correctamente",
                        Toast.LENGTH_SHORT
                    ).show()
                },
                enabled = estrellas > 0 &&
                        comentario.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = verde
                )
            ) {

                Text(
                    if (resenaPropia == null) {
                        "Publicar reseña"
                    } else {
                        "Guardar cambios"
                    }
                )
            }

            if (resenaPropia != null) {

                TextButton(
                    onClick = {
                        confirmarEliminar = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        "Eliminar mi reseña",
                        color = Color.Red
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        HorizontalDivider()

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Opiniones de usuarios",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(15.dp))

        if (resenas.isEmpty()) {

            Text(
                "Todavía no hay reseñas. ¡Sé el primero en opinar!"
            )
        }

        resenas.forEach { resena ->

            TarjetaResena(
                usuario = if (
                    resena.correo == correoUsuario
                ) {
                    "${resena.usuario} (Tú)"
                } else {
                    resena.usuario
                },
                estrellas = "★".repeat(resena.estrellas) +
                        "☆".repeat(5 - resena.estrellas),
                comentario = resena.comentario
            )

            Spacer(modifier = Modifier.height(15.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedButton(
            onClick = {
                navController.popBackStack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Regresar")
        }
    }

    if (confirmarEliminar) {

        AlertDialog(
            onDismissRequest = {
                confirmarEliminar = false
            },
            title = {
                Text("Eliminar reseña")
            },
            text = {
                Text("¿Deseas eliminar tu reseña?")
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        DatosResenas.eliminar(
                            context,
                            nombre,
                            correoUsuario
                        )

                        estrellas = 0
                        comentario = ""
                        confirmarEliminar = false

                        Toast.makeText(
                            context,
                            "Reseña eliminada",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                ) {
                    Text("Eliminar", color = Color.Red)
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        confirmarEliminar = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun TarjetaResena(
    usuario: String,
    estrellas: String,
    comentario: String
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFA2E87F)
        )
    ) {

        Column(
            modifier = Modifier.padding(20.dp)
        ) {

            Text(
                text = usuario,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = estrellas,
                color = Color(0xFF8A6200),
                fontSize = 22.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(comentario)
        }
    }
}
