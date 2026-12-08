package udg.cuvalles.fitlife

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@Composable
fun Perfil(navController: NavController) {

    val context = LocalContext.current

    val datos = context.getSharedPreferences(
        "FitLife", Context.MODE_PRIVATE
    )

    val nombre = datos.getString("nombre", "Usuario")
    val correo = datos.getString("correo", "usuario@fitlife.com")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(40.dp))

        Text(
            text = "FitLife",
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF409526)
        )

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Mi perfil",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(30.dp))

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
                    text = "Información personal",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Nombre",
                    fontWeight = FontWeight.Bold
                )

                Text(nombre ?: "Usuario")

                Spacer(modifier = Modifier.height(15.dp))

                Text(
                    text = "Correo electrónico",
                    fontWeight = FontWeight.Bold
                )

                Text(correo ?: "usuario@fitlife.com")
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        Button(
            onClick = {
                navController.navigate("favoritos")
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF409526)
            )
        ) {
            Text("Mis gimnasios favoritos")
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
