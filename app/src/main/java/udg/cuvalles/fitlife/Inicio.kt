package udg.cuvalles.fitlife

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
    val verde = Color(0xFF409526)
    val verdeClaro = Color(0xFFE2F5D8)

    val sesion = context.getSharedPreferences(
        "FitLife", Context.MODE_PRIVATE
    )

    var nombreUsuario by remember {
        mutableStateOf(sesion.getString("nombre", "Usuario") ?: "Usuario")
    }

    val primerNombre = nombreUsuario.trim()
        .substringBefore(" ")
        .ifBlank { "Usuario" }

    val correoUsuario = sesion.getString("correo", "") ?: ""

    val gimnasios = remember { listaGimnasios() }

    val datosFavoritos = context.getSharedPreferences(
        "Favoritos_$correoUsuario", Context.MODE_PRIVATE
    )

    var cantidadFavoritos by remember(correoUsuario) {
        mutableStateOf(gimnasios.count {
            correoUsuario.isNotBlank() &&
                    datosFavoritos.getBoolean(it.nombre, false)
        })
    }

    DisposableEffect(sesion, datosFavoritos) {

        val listenerSesion = android.content.SharedPreferences
            .OnSharedPreferenceChangeListener { _, clave ->
                if (clave == "nombre") {
                    nombreUsuario = sesion.getString("nombre", "Usuario")
                        ?: "Usuario"
                }
            }

        val listenerFavoritos = android.content.SharedPreferences
            .OnSharedPreferenceChangeListener { _, _ ->
                cantidadFavoritos = gimnasios.count {
                    correoUsuario.isNotBlank() &&
                            datosFavoritos.getBoolean(it.nombre, false)
                }
            }

        sesion.registerOnSharedPreferenceChangeListener(listenerSesion)
        datosFavoritos.registerOnSharedPreferenceChangeListener(listenerFavoritos)

        onDispose {
            sesion.unregisterOnSharedPreferenceChangeListener(listenerSesion)
            datosFavoritos.unregisterOnSharedPreferenceChangeListener(listenerFavoritos)
        }
    }

    val cambios = observarResenas()

    val calificaciones = remember(cambios) {
        gimnasios.associate {
            it.nombre to DatosResenas.promedio(context, it.nombre)
        }
    }

    val destacados = gimnasios.sortedByDescending {
        calificaciones[it.nombre] ?: 0.0
    }

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = verdeClaro) {

                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Text("⌂", fontSize = 27.sp) },
                    label = { Text("Inicio") },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color(0xFFA2E87F),
                        selectedIconColor = verde,
                        selectedTextColor = verde
                    )
                )

                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("gimnasios") },
                    icon = { Text("⌕", fontSize = 27.sp) },
                    label = { Text("Buscar") },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color(0xFF40533A),
                        unselectedTextColor = Color(0xFF40533A)
                    )
                )

                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("favoritos") },
                    icon = { Text("♡", fontSize = 27.sp) },
                    label = { Text("Favoritos") },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color(0xFF40533A),
                        unselectedTextColor = Color(0xFF40533A)
                    )
                )

                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("perfil") },
                    icon = { Text("●", fontSize = 23.sp) },
                    label = { Text("Perfil") },
                    colors = NavigationBarItemDefaults.colors(
                        unselectedIconColor = Color(0xFF40533A),
                        unselectedTextColor = Color(0xFF40533A)
                    )
                )
            }
        }
    ) { espacio ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(espacio)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {

            Spacer(Modifier.height(15.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Image(
                    painter = painterResource(R.drawable.logo_fitlife),
                    contentDescription = "FitLife",
                    modifier = Modifier.size(85.dp),
                    contentScale = ContentScale.Fit
                )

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
                        "Cerrar sesión",
                        color = Color.Red,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            Text(
                "¡Hola, $primerNombre!",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = verde
            )

            Text(
                "Hoy es un buen día para entrenar.",
                fontSize = 15.sp
            )

            Spacer(Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF347D20)
                )
            ) {

                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    Text(
                        "ENCUENTRA TU GIMNASIO",
                        color = Color(0xFFC9F4B5),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Tu próximo reto comienza aquí",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Explora instalaciones, compara precios y elige tu gimnasio ideal.",
                        color = Color.White,
                        fontSize = 14.sp
                    )

                    Button(
                        onClick = { navController.navigate("gimnasios") },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = verde
                        )
                    ) {
                        Text(
                            "Explorar gimnasios →",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                EstadisticaInicio(
                    cantidad = gimnasios.size,
                    titulo = "Gimnasios",
                    modifier = Modifier.weight(1f)
                )

                EstadisticaInicio(
                    cantidad = cantidadFavoritos,
                    titulo = "Mis favoritos",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "Accesos rápidos",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                AccesoRapido(
                    simbolo = "⌕",
                    titulo = "Buscar",
                    descripcion = "Explora gimnasios",
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate("gimnasios") }
                )

                AccesoRapido(
                    simbolo = "⇄",
                    titulo = "Comparar",
                    descripcion = "Precios y opiniones",
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate("comparador") }
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                AccesoRapido(
                    simbolo = "♡",
                    titulo = "Favoritos",
                    descripcion = "Tus gimnasios",
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate("favoritos") }
                )

                AccesoRapido(
                    simbolo = "●",
                    titulo = "Mi perfil",
                    descripcion = "Tu información",
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate("perfil") }
                )
            }

            Spacer(Modifier.height(25.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "Gimnasios destacados",
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                TextButton(
                    onClick = { navController.navigate("gimnasios") }
                ) {
                    Text("Ver todos", color = verde)
                }
            }

            Spacer(Modifier.height(10.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(15.dp)
            ) {

                items(destacados, key = { it.nombre }) { gimnasio ->

                    Card(
                        onClick = {

                            val nombre = Uri.encode(gimnasio.nombre)
                            val precio = Uri.encode(gimnasio.precio)
                            val horario = Uri.encode(gimnasio.horario)

                            navController.navigate(
                                "detalle/$nombre/$precio/$horario"
                            )
                        },
                        modifier = Modifier.width(220.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFA2E87F)
                        )
                    ) {

                        Image(
                            painter = painterResource(
                                imagenGimnasio(gimnasio.nombre)
                            ),
                            contentDescription = gimnasio.nombre,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(135.dp),
                            contentScale = ContentScale.Crop
                        )

                        Column(
                            modifier = Modifier.padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {

                            Text(
                                gimnasio.nombre,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF20351B)
                            )

                            Text(
                                gimnasio.precio,
                                color = Color(0xFF20351B)
                            )

                            Text(
                                DatosResenas.textoPromedio(
                                    calificaciones[gimnasio.nombre] ?: 0.0
                                ),
                                color = Color(0xFF805B00),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(25.dp))

            Text(
                "FitLife · Encuentra tu mejor versión",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun EstadisticaInicio(
    cantidad: Int,
    titulo: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE2F5D8)
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                cantidad.toString(),
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF409526)
            )

            Text(
                titulo,
                color = Color(0xFF263D20)
            )
        }
    }
}

@Composable
fun AccesoRapido(
    simbolo: String,
    titulo: String,
    descripcion: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    OutlinedCard(
        onClick = onClick,
        modifier = modifier.height(135.dp),
        shape = RoundedCornerShape(18.dp)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                simbolo,
                fontSize = 30.sp,
                color = Color(0xFF409526)
            )

            Spacer(Modifier.height(5.dp))

            Text(
                titulo,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                descripcion,
                fontSize = 12.sp
            )
        }
    }
}
