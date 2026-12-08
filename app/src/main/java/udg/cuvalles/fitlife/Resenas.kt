package udg.cuvalles.fitlife

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun Resenas(
    navController: NavController,
    nombre: String
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Text(
            text = "Reseñas",
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF409526)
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
                    text = "★★★★☆ 4.0",
                    fontSize = 22.sp,
                    color = Color(0xFF409526)
                )

                Text("3 reseñas de ejemplo")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        TarjetaResena(
            "Juan",
            "★★★★★",
            "Muy buen gimnasio, tiene bastante equipo."
        )

        Spacer(modifier = Modifier.height(15.dp))

        TarjetaResena(
            "María",
            "★★★★☆",
            "Buenas instalaciones."
        )

        Spacer(modifier = Modifier.height(15.dp))

        TarjetaResena(
            "Carlos",
            "★★★☆☆",
            "El equipo está en buenas condiciones."
        )

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = {
                navController.popBackStack()
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF409526)
            )
        ) {
            Text("Regresar")
        }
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
                color = Color(0xFF409526),
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(comentario)
        }
    }
}
