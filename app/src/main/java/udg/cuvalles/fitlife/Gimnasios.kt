package udg.cuvalles.fitlife

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

data class Gimnasio(
    val nombre: String,
    val precio: String,
    val horario: String
) {

    val precioNumerico: Int
        get() = precio.filter {
            it.isDigit()
        }.toIntOrNull() ?: 0
}

fun listaGimnasios(): List<Gimnasio> {

    return listOf(
        Gimnasio("Power Gym", "$450 al mes", "6:00 am - 10:00 pm"),
        Gimnasio("Fit Center", "$350 al mes", "7:00 am - 9:00 pm"),
        Gimnasio("Zona Fitness", "$400 al mes", "6:00 am - 9:00 pm"),
        Gimnasio("Energy Gym", "$500 al mes", "5:00 am - 10:00 pm")
    )
}

fun imagenGimnasio(nombre: String): Int {

    return when (nombre) {
        "Power Gym" -> R.drawable.power_gym
        "Fit Center" -> R.drawable.fit_center
        "Zona Fitness" -> R.drawable.zona_fitness
        "Energy Gym" -> R.drawable.energy_gym
        else -> R.drawable.logo_fitlife
    }
}

@Composable
fun Gimnasios(navController: NavController) {

    val context = LocalContext.current
    val verde = Color(0xFF409526)

    var busqueda by rememberSaveable {
        mutableStateOf("")
    }

    var precioMaximo by rememberSaveable {
        mutableStateOf(500f)
    }

    var calificacionMinima by rememberSaveable {
        mutableStateOf(0)
    }

    var orden by rememberSaveable {
        mutableStateOf("Predeterminado")
    }

    var mostrarFiltros by rememberSaveable {
        mutableStateOf(false)
    }

    val gimnasios = remember {
        listaGimnasios()
    }

    val cambios = observarResenas()

    val calificaciones = remember(cambios) {

        gimnasios.associate { gimnasio ->

            gimnasio.nombre to DatosResenas.promedio(
                context,
                gimnasio.nombre
            )
        }
    }

    val resultados = gimnasios.filter { gimnasio ->

        gimnasio.nombre.contains(
            busqueda.trim(),
            ignoreCase = true
        ) &&
                gimnasio.precioNumerico <= precioMaximo &&
                (calificaciones[gimnasio.nombre] ?: 0.0) >=
                calificacionMinima
    }

    val gimnasiosFiltrados = when (orden) {

        "Menor precio" -> resultados.sortedBy {
            it.precioNumerico
        }

        "Mayor precio" -> resultados.sortedByDescending {
            it.precioNumerico
        }

        "Mejor calificación" -> resultados.sortedByDescending {
            calificaciones[it.nombre] ?: 0.0
        }

        else -> resultados
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Gimnasios",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = verde
        )

        Text("Encuentra tu gimnasio ideal")

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedTextField(
            value = busqueda,
            onValueChange = {
                busqueda = it
            },
            label = {
                Text("Buscar gimnasio")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(10.dp))

        OutlinedButton(
            onClick = {
                mostrarFiltros = !mostrarFiltros
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                if (mostrarFiltros) {
                    "Ocultar filtros"
                } else {
                    "Filtros y ordenamiento"
                }
            )
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {

            if (mostrarFiltros) {

                item {

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(15.dp)
                        ) {

                            Text(
                                text = "Precio máximo: $${precioMaximo.toInt()}",
                                fontWeight = FontWeight.Bold
                            )

                            Slider(
                                value = precioMaximo,
                                onValueChange = {
                                    precioMaximo = it
                                },
                                valueRange = 350f..500f,
                                steps = 2,
                                colors = SliderDefaults.colors(
                                    thumbColor = verde,
                                    activeTrackColor = verde
                                )
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween
                            ) {
                                Text("$350")
                                Text("$500")
                            }

                            Spacer(modifier = Modifier.height(15.dp))

                            Text(
                                text = "Calificación mínima",
                                fontWeight = FontWeight.Bold
                            )

                            SelectorFiltro(
                                opciones = listOf(
                                    "Todas",
                                    "3 estrellas",
                                    "4 estrellas",
                                    "5 estrellas"
                                ),
                                seleccionado = when (calificacionMinima) {
                                    3 -> "3 estrellas"
                                    4 -> "4 estrellas"
                                    5 -> "5 estrellas"
                                    else -> "Todas"
                                },
                                alSeleccionar = {

                                    calificacionMinima = when (it) {
                                        "3 estrellas" -> 3
                                        "4 estrellas" -> 4
                                        "5 estrellas" -> 5
                                        else -> 0
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Ordenar por",
                                fontWeight = FontWeight.Bold
                            )

                            SelectorFiltro(
                                opciones = listOf(
                                    "Predeterminado",
                                    "Menor precio",
                                    "Mayor precio",
                                    "Mejor calificación"
                                ),
                                seleccionado = orden,
                                alSeleccionar = {
                                    orden = it
                                }
                            )

                            TextButton(
                                onClick = {

                                    busqueda = ""
                                    precioMaximo = 500f
                                    calificacionMinima = 0
                                    orden = "Predeterminado"
                                }
                            ) {
                                Text("Limpiar filtros")
                            }
                        }
                    }
                }
            }

            item {

                Text(
                    text = "${gimnasiosFiltrados.size} gimnasios encontrados",
                    fontSize = 14.sp
                )
            }

            if (gimnasiosFiltrados.isEmpty()) {

                item {

                    Text(
                        "No se encontraron gimnasios con estos filtros."
                    )
                }
            }

            items(
                items = gimnasiosFiltrados,
                key = { it.nombre }
            ) { gimnasio ->

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFA2E87F)
                    )
                ) {

                    Image(
                        painter = painterResource(
                            id = imagenGimnasio(gimnasio.nombre)
                        ),
                        contentDescription = gimnasio.nombre,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp),
                        contentScale = ContentScale.Crop
                    )

                    Column(
                        modifier = Modifier.padding(20.dp)
                    ) {

                        Text(
                            text = gimnasio.nombre,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = DatosResenas.textoPromedio(
                                calificaciones[gimnasio.nombre] ?: 0.0
                            ),
                            color = Color(0xFF805B00),
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text("Precio: ${gimnasio.precio}")

                        Text("Horario: ${gimnasio.horario}")

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = {

                                val nombre = Uri.encode(gimnasio.nombre)
                                val precio = Uri.encode(gimnasio.precio)
                                val horario = Uri.encode(gimnasio.horario)

                                navController.navigate(
                                    "detalle/$nombre/$precio/$horario"
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = verde
                            )
                        ) {
                            Text("Ver detalles")
                        }
                    }
                }
            }
        }

        TextButton(
            onClick = {
                navController.popBackStack()
            }
        ) {
            Text("Regresar")
        }
    }
}

@Composable
fun SelectorFiltro(
    opciones: List<String>,
    seleccionado: String,
    alSeleccionar: (String) -> Unit
) {

    var expandido by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {

        OutlinedButton(
            onClick = {
                expandido = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("$seleccionado ▼")
        }

        DropdownMenu(
            expanded = expandido,
            onDismissRequest = {
                expandido = false
            }
        ) {

            opciones.forEach { opcion ->

                DropdownMenuItem(
                    text = {
                        Text(opcion)
                    },
                    onClick = {

                        alSeleccionar(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}
