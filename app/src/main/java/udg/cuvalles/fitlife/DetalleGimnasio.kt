
package udg.cuvalles.fitlife

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun DetalleGimnasio(
    navController: NavController,
    nombre: String,
    precio: String,
    horario: String
) {

    val context = LocalContext.current

    val sesion = context.getSharedPreferences(
        "FitLife", Context.MODE_PRIVATE
    )

    val correoUsuario = sesion.getString("correo", "") ?: ""

    val datos = context.getSharedPreferences(
        "Favoritos_$correoUsuario",
        Context.MODE_PRIVATE
    )

    var favorito by remember(correoUsuario, nombre) {
        mutableStateOf(datos.getBoolean(nombre, false))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = nombre,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF409526)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Image(
            painter = painterResource(
                id = imagenGimnasio(nombre)
            ),
            contentDescription = nombre,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(16.dp)),
            contentScale = ContentScale.Crop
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
                    text = "Información",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(15.dp))

                Text("Precio: $precio")

                Spacer(modifier = Modifier.height(10.dp))

                Text("Horario: $horario")
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Servicios",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text("• Área de pesas")
        Text("• Área de cardio")
        Text("• Entrenadores")
        Text("• Regaderas")

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Valoración",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "★★★★☆ 4.0",
            fontSize = 25.sp,
            color = Color(0xFFFFB300)
        )

        Text("Buenas instalaciones y ambiente agradable.")

        TextButton(
            onClick = {
                navController.navigate(
                    "resenas/${Uri.encode(nombre)}"
                )
            }
        ) {
            Text(
                text = "Ver reseñas",
                color = Color(0xFF409526)
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        Button(
            onClick = {

                if (favorito) {

                    favorito = false

                    datos.edit()
                        .remove(nombre)
                        .apply()

                    Toast.makeText(
                        context,
                        "Eliminado de favoritos",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    favorito = true

                    datos.edit()
                        .putBoolean(nombre, true)
                        .apply()

                    Toast.makeText(
                        context,
                        "Agregado a favoritos",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            enabled = correoUsuario.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF409526)
            )
        ) {

            if (favorito) {
                Text("Quitar de favoritos")
            } else {
                Text("Agregar a favoritos")
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = {

                val mensaje = "Gimnasio: $nombre\n" +
                        "Precio: $precio\n" +
                        "Horario: $horario\n" +
                        "Descubre más en FitLife."

                val intent = Intent(Intent.ACTION_SEND)

                intent.type = "text/plain"

                intent.putExtra(Intent.EXTRA_TEXT, mensaje)

                context.startActivity(
                    Intent.createChooser(
                        intent,
                        "Compartir gimnasio"
                    )
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF409526)
            )
        ) {
            Text("Compartir gimnasio")
        }

        Spacer(modifier = Modifier.height(10.dp))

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
