
package udg.cuvalles.fitlife

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun Comparador(navController: NavController) {

    val context = LocalContext.current
    val verde = Color(0xFF409526)

    val gimnasios = remember {
        listaGimnasios()
    }

    var nombrePrimero by rememberSaveable {
        mutableStateOf("Power Gym")
    }

    var nombreSegundo by rememberSaveable {
        mutableStateOf("Fit Center")
    }

    val primero = gimnasios.first {
        it.nombre == nombrePrimero
    }

    val segundo = gimnasios.first {
        it.nombre == nombreSegundo
    }

    val cambios = observarResenas()

    val promedioPrimero = remember(nombrePrimero, cambios) {
        DatosResenas.promedio(context, nombrePrimero)
    }

    val promedioSegundo = remember(nombreSegundo, cambios) {
        DatosResenas.promedio(context, nombreSegundo)
    }

    val diferencia = kotlin.math.abs(
        primero.precioNumerico - segundo.precioNumerico
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Comparador",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = verde
        )

        Text(
            "Compara dos gimnasios y elige el mejor para ti."
        )

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Primer gimnasio",
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        SelectorGimnasio(
            gimnasios = gimnasios,
            seleccionado = nombrePrimero,
            alSeleccionar = {
                nombrePrimero = it
            }
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Segundo gimnasio",
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        SelectorGimnasio(
            gimnasios = gimnasios,
            seleccionado = nombreSegundo,
            alSeleccionar = {
                nombreSegundo = it
            }
        )

        Spacer(modifier = Modifier.height(25.dp))

        if (nombrePrimero == nombreSegundo) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFE0B2)
                )
            ) {

                Text(
                    text = "Selecciona dos gimnasios diferentes.",
                    modifier = Modifier.padding(20.dp),
                    color = Color(0xFF795000)
                )
            }

        } else {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                TarjetaComparacion(
                    gimnasio = primero,
                    promedio = promedioPrimero,
                    economico = primero.precioNumerico <
                            segundo.precioNumerico,
                    modifier = Modifier.weight(1f),
                    navController = navController
                )

                TarjetaComparacion(
                    gimnasio = segundo,
                    promedio = promedioSegundo,
                    economico = segundo.precioNumerico <
                            primero.precioNumerico,
                    modifier = Modifier.weight(1f),
                    navController = navController
                )
            }

            Spacer(modifier = Modifier.height(25.dp))

            Text(
                text = "Resultados",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(15.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE2F5D8)
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "Más económico",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = verde
                    )

                    Text(
                        text = when {

                            primero.precioNumerico <
                                    segundo.precioNumerico ->
                                primero.nombre

                            segundo.precioNumerico <
                                    primero.precioNumerico ->
                                segundo.nombre

                            else -> "Mismo precio"
                        },
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF263D20)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Diferencia mensual: $${diferencia}",
                        color = Color(0xFF263D20)
                    )

                    Text(
                        text = "Ahorro anual: $${diferencia * 12}",
                        color = Color(0xFF263D20)
                    )
                }
            }

            Spacer(modifier = Modifier.height(15.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFF3CD)
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "★ Mejor valorado",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF805B00)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = when {

                            promedioPrimero == 0.0 &&
                                    promedioSegundo == 0.0 ->
                                "Todavía no hay calificaciones"

                            promedioPrimero == 0.0 ->
                                "${segundo.nombre} es el único con calificaciones"

                            promedioSegundo == 0.0 ->
                                "${primero.nombre} es el único con calificaciones"

                            promedioPrimero > promedioSegundo ->
                                primero.nombre

                            promedioSegundo > promedioPrimero ->
                                segundo.nombre

                            else ->
                                "Ambos tienen la misma calificación"
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF604500)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        OutlinedButton(
            onClick = {
                navController.popBackStack()
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Regresar")
        }
    }
}

@Composable
fun SelectorGimnasio(
    gimnasios: List<Gimnasio>,
    seleccionado: String,
    alSeleccionar: (String) -> Unit
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {

        gimnasios.chunked(2).forEach { grupo ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                grupo.forEach { gimnasio ->

                    Button(
                        onClick = {
                            alSeleccionar(gimnasio.nombre)
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (
                                seleccionado == gimnasio.nombre
                            ) {
                                Color(0xFF409526)
                            } else {
                                Color(0xFFE2F5D8)
                            },
                            contentColor = if (
                                seleccionado == gimnasio.nombre
                            ) {
                                Color.White
                            } else {
                                Color(0xFF263D20)
                            }
                        )
                    ) {

                        Text(
                            text = gimnasio.nombre,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaComparacion(
    gimnasio: Gimnasio,
    promedio: Double,
    economico: Boolean,
    modifier: Modifier = Modifier,
    navController: NavController
) {

    Card(
        modifier = modifier,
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
                .height(125.dp),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = gimnasio.nombre,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = Color(0xFF20351B)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Mensualidad",
                fontSize = 13.sp,
                color = Color(0xFF20351B)
            )

            Text(
                text = "$${gimnasio.precioNumerico}",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF20351B)
            )

            if (economico) {

                Surface(
                    color = Color(0xFF409526),
                    shape = RoundedCornerShape(10.dp)
                ) {

                    Text(
                        text = "Más económico",
                        modifier = Modifier.padding(6.dp),
                        fontSize = 11.sp,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(15.dp))

            HorizontalDivider(
                color = Color(0xFF83C46B)
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = "Horario",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF20351B)
            )

            Text(
                text = gimnasio.horario,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                color = Color(0xFF20351B)
            )

            Spacer(modifier = Modifier.height(15.dp))

            Text(
                text = "Valoración",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF20351B)
            )

            Text(
                text = DatosResenas.textoPromedio(promedio),
                color = Color(0xFF805B00),
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(15.dp))

            Button(
                onClick = {

                    val nombre = Uri.encode(gimnasio.nombre)
                    val precio = Uri.encode(gimnasio.precio)
                    val horario = Uri.encode(gimnasio.horario)

                    navController.navigate(
                        "detalle/$nombre/$precio/$horario"
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF409526)
                )
            ) {

                Text(
                    text = "Ver detalles",
                    fontSize = 12.sp
                )
            }
        }
    }
}
