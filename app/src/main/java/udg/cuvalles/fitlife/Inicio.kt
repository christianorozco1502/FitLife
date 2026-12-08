
package udg.cuvalles.fitlife

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
fun Inicio(navController: NavController) {

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(30.dp))

        Image(
            painter = painterResource(
                id = R.drawable.logo_fitlife
            ),
            contentDescription = "Logotipo de FitLife",
            modifier = Modifier.size(200.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "¡Bienvenido!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF409526)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Encuentra tu gimnasio ideal",
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(35.dp))

        Button(
            onClick = {
                navController.navigate("gimnasios")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(65.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF409526)
            )
        ) {
            Text(
                text = "Ver gimnasios",
                fontSize = 18.sp
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedButton(
            onClick = {
                navController.navigate("favoritos")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
        ) {
            Text(
                text = "Favoritos",
                fontSize = 16.sp,
                color = Color(0xFF409526)
            )
        }

        Spacer(modifier = Modifier.height(15.dp))

        OutlinedButton(
            onClick = {
                navController.navigate("perfil")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp)
        ) {
            Text(
                text = "Perfil",
                fontSize = 16.sp,
                color = Color(0xFF409526)
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        TextButton(
            onClick = {

                Usuarios.cerrarSesion(context)

                Toast.makeText(
                    context,
                    "Sesión cerrada correctamente",
                    Toast.LENGTH_SHORT
                ).show()

                navController.navigate("login") {
                    popUpTo("inicio") {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }
        ) {
            Text(
                text = "Cerrar sesión",
                color = Color.Red
            )
        }
    }
}
