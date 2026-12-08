package udg.cuvalles.fitlife

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

data class ResenaUsuario(
    val correo: String,
    val usuario: String,
    val estrellas: Int,
    val comentario: String
)

object DatosResenas {

    fun almacenamiento(context: Context): SharedPreferences {
        return context.getSharedPreferences(
            "ResenasFitLife",
            Context.MODE_PRIVATE
        )
    }

    fun obtener(
        context: Context,
        gimnasio: String
    ): List<ResenaUsuario> {

        val informacion = almacenamiento(context)
            .getString(gimnasio, "[]") ?: "[]"

        val arreglo = JSONArray(informacion)
        val resenas = mutableListOf<ResenaUsuario>()

        for (i in 0 until arreglo.length()) {

            val objeto = arreglo.getJSONObject(i)

            resenas.add(
                ResenaUsuario(
                    correo = objeto.getString("correo"),
                    usuario = objeto.getString("usuario"),
                    estrellas = objeto.getInt("estrellas"),
                    comentario = objeto.getString("comentario")
                )
            )
        }

        return resenas
    }

    fun guardar(
        context: Context,
        gimnasio: String,
        resena: ResenaUsuario
    ) {

        if (resena.correo.isBlank() ||
            resena.estrellas !in 1..5 ||
            resena.comentario.isBlank()
        ) return

        val resenas = obtener(context, gimnasio)
            .filterNot { it.correo == resena.correo }
            .toMutableList()

        resenas.add(0, resena)

        guardarLista(context, gimnasio, resenas)
    }

    fun eliminar(
        context: Context,
        gimnasio: String,
        correo: String
    ) {

        val resenas = obtener(context, gimnasio)
            .filterNot { it.correo == correo }

        guardarLista(context, gimnasio, resenas)
    }

    private fun guardarLista(
        context: Context,
        gimnasio: String,
        resenas: List<ResenaUsuario>
    ) {

        val arreglo = JSONArray()

        resenas.forEach { resena ->

            val objeto = JSONObject().apply {
                put("correo", resena.correo)
                put("usuario", resena.usuario)
                put("estrellas", resena.estrellas)
                put("comentario", resena.comentario)
            }

            arreglo.put(objeto)
        }

        almacenamiento(context).edit()
            .putString(gimnasio, arreglo.toString())
            .apply()
    }

    fun promedio(
        context: Context,
        gimnasio: String
    ): Double {

        val resenas = obtener(context, gimnasio)

        return if (resenas.isEmpty()) {
            0.0
        } else {
            resenas.map { it.estrellas }.average()
        }
    }

    fun textoPromedio(promedio: Double): String {

        return if (promedio == 0.0) {
            "Sin calificaciones"
        } else {
            "★ " + String.format(
                Locale.US,
                "%.1f",
                promedio
            ) + " / 5"
        }
    }
}

@Composable
fun observarResenas(): Int {

    val context = LocalContext.current
    val datos = remember(context) {
        DatosResenas.almacenamiento(context)
    }

    var cambios by remember(datos) {
        mutableStateOf(0)
    }

    DisposableEffect(datos) {

        val listener =
            SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
                cambios++
            }

        datos.registerOnSharedPreferenceChangeListener(listener)

        onDispose {
            datos.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    return cambios
}
