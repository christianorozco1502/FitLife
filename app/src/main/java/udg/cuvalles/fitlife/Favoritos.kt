
package udg.cuvalles.fitlife

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun Favoritos(navController: NavController) {

    val context = LocalContext.current

    val sesion = context.getSharedPreferences(
        "FitLife", Context.MODE_PRIVATE
    )

    val correoUsuario = sesion.getString("correo", "") ?: ""

    val datos = context.getSharedPreferences(
        "Favoritos_$correoUsuario",
        Context.MODE_PRIVATE
    )

    val gimnasios = listOf(
        Gimnasio("Power Gym", "$450 al mes", "6:00 am - 10:00 pm"),
        Gimnasio("Fit Center", "$350 al mes", "7:00 am - 9:00 pm"),
        Gimnasio("Zona Fitness", "$400 al mes", "6:00 am - 9:00 pm"),
        Gimnasio("Energy Gym", "$500 al mes", "5:00 am - 10:00 pm")
    )

    var favoritos by remember(correoUsuario) {
        mutableStateOf(
            gimnasios.filter {
                correoUsuario.isNotBlank() &&
                        datos.getBoolean(it.nombre, false)
            }
        )
    }

    DisposableEffect(datos) {

        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->

            favoritos = gimnasios.filter {
                correoUsuario.isNotBlank() &&
                        datos.getBoolean(it.nombre, false)
            }
        }

        datos.registerOnSharedPreferenceChangeListener(listener)

        favoritos = gimnasios.filter {
            correoUsuario.isNotBlank() &&
                    datos.getBoolean(it.nombre, false)
        }

        onDispose {
            datos.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Favoritos",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF409526)
        )

        Text("Tus gimnasios guardados")

        Spacer(modifier = Modifier.height(20.dp))

        if (favoritos.isEmpty()) {
            Text("Todavía no tienes gimnasios favoritos")
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {

            items(
                items = favoritos,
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
                                containerColor = Color(0xFF409526)
                            )
                        ) {
                            Text("Ver detalles")
                        }

                        TextButton(
                            onClick = {

                                datos.edit()
                                    .remove(gimnasio.nombre)
                                    .apply()

                                favoritos = gimnasios.filter {
                                    datos.getBoolean(it.nombre, false)
                                }

                                Toast.makeText(
                                    context,
                                    "Eliminado de favoritos",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        ) {
                            Text(
                                text = "Quitar de favoritos",
                                color = Color.Red
                            )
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
