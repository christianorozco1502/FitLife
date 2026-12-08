package udg.cuvalles.fitlife

import android.content.Context
import android.os.Build
import android.util.Base64
import org.json.JSONObject
import java.security.SecureRandom
import java.security.MessageDigest
import java.util.Locale
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object Usuarios {

    private fun almacenamiento(context: Context) =
        context.getSharedPreferences(
            "UsuariosFitLife",
            Context.MODE_PRIVATE
        )

    private fun sesion(context: Context) =
        context.getSharedPreferences(
            "FitLife",
            Context.MODE_PRIVATE
        )

    private fun normalizarCorreo(correo: String): String {
        return correo.trim().lowercase(Locale.ROOT)
    }

    private fun algoritmoCompatible(): String {

        return if (Build.VERSION.SDK_INT >= 26) {
            "PBKDF2WithHmacSHA256"
        } else {
            "PBKDF2WithHmacSHA1"
        }
    }

    private fun generarHash(
        contrasena: String,
        salt: ByteArray,
        algoritmo: String,
        iteraciones: Int
    ): ByteArray {

        val especificacion = PBEKeySpec(
            contrasena.toCharArray(),
            salt,
            iteraciones,
            256
        )

        return try {

            SecretKeyFactory
                .getInstance(algoritmo)
                .generateSecret(especificacion)
                .encoded

        } finally {

            especificacion.clearPassword()
        }
    }

    private fun protegerContrasena(
        usuario: JSONObject,
        contrasena: String
    ) {

        val salt = ByteArray(16)

        SecureRandom().nextBytes(salt)

        val algoritmo = algoritmoCompatible()

        val iteraciones = if (
            algoritmo == "PBKDF2WithHmacSHA256"
        ) {
            600000
        } else {
            1300000
        }

        val hash = generarHash(
            contrasena,
            salt,
            algoritmo,
            iteraciones
        )

        usuario.put("algoritmo", algoritmo)
        usuario.put("iteraciones", iteraciones)

        usuario.put(
            "salt",
            Base64.encodeToString(
                salt,
                Base64.NO_WRAP
            )
        )

        usuario.put(
            "hash",
            Base64.encodeToString(
                hash,
                Base64.NO_WRAP
            )
        )
    }

    private fun obtenerUsuario(
        context: Context,
        correo: String
    ): JSONObject? {

        val informacion = almacenamiento(context)
            .getString(
                "usuario_${normalizarCorreo(correo)}",
                null
            ) ?: return null

        return JSONObject(informacion)
    }

    private fun verificarContrasena(
        usuario: JSONObject,
        contrasena: String
    ): Boolean {

        val algoritmo = usuario.optString(
            "algoritmo",
            "PBKDF2WithHmacSHA256"
        )

        val iteraciones = usuario.optInt(
            "iteraciones",
            600000
        )

        val salt = Base64.decode(
            usuario.getString("salt"),
            Base64.NO_WRAP
        )

        val hashGuardado = Base64.decode(
            usuario.getString("hash"),
            Base64.NO_WRAP
        )

        val hashIngresado = generarHash(
            contrasena,
            salt,
            algoritmo,
            iteraciones
        )

        return MessageDigest.isEqual(
            hashGuardado,
            hashIngresado
        )
    }

    fun existeUsuario(
        context: Context,
        correo: String
    ): Boolean {

        val correoNormalizado = normalizarCorreo(correo)

        return correoNormalizado == "usuario@fitlife.com" ||
                almacenamiento(context).contains(
                    "usuario_$correoNormalizado"
                )
    }

    @Synchronized
    fun registrar(
        context: Context,
        nombre: String,
        correo: String,
        contrasena: String
    ): Boolean {

        val correoNormalizado = normalizarCorreo(correo)

        if (
            nombre.isBlank() ||
            !android.util.Patterns.EMAIL_ADDRESS
                .matcher(correoNormalizado).matches() ||
            contrasena.length < 6 ||
            existeUsuario(context, correoNormalizado)
        ) {
            return false
        }

        val usuario = JSONObject().apply {

            put("nombre", nombre.trim())
            put("correo", correoNormalizado)
        }

        protegerContrasena(
            usuario,
            contrasena
        )

        return almacenamiento(context).edit()
            .putString(
                "usuario_$correoNormalizado",
                usuario.toString()
            )
            .commit()
    }

    @Synchronized
    fun iniciarSesion(
        context: Context,
        correo: String,
        contrasena: String
    ): Boolean {

        val correoNormalizado = normalizarCorreo(correo)

        if (
            correoNormalizado == "usuario@fitlife.com" &&
            contrasena == "123456"
        ) {

            guardarSesion(
                context,
                "Usuario FitLife",
                correoNormalizado
            )

            return true
        }

        val usuario = obtenerUsuario(
            context,
            correoNormalizado
        ) ?: return false

        if (!verificarContrasena(usuario, contrasena)) {
            return false
        }

        guardarSesion(
            context,
            usuario.getString("nombre"),
            usuario.getString("correo")
        )

        return true
    }

    @Synchronized
    fun actualizarNombre(
        context: Context,
        nuevoNombre: String
    ): Boolean {

        val datosSesion = sesion(context)

        val correo = datosSesion.getString(
            "correo",
            ""
        ) ?: ""

        val nombreLimpio = nuevoNombre.trim()

        if (
            !datosSesion.getBoolean("sesionActiva", false) ||
            correo.isBlank() ||
            nombreLimpio.length < 2 ||
            nombreLimpio.length > 80 ||
            correo == "usuario@fitlife.com"
        ) {
            return false
        }

        val usuario = obtenerUsuario(
            context,
            correo
        ) ?: return false

        usuario.put(
            "nombre",
            nombreLimpio
        )

        val guardado = almacenamiento(context).edit()
            .putString(
                "usuario_$correo",
                usuario.toString()
            )
            .commit()

        if (!guardado) {
            return false
        }

        datosSesion.edit()
            .putString("nombre", nombreLimpio)
            .apply()

        return true
    }

    @Synchronized
    fun cambiarContrasena(
        context: Context,
        contrasenaActual: String,
        nuevaContrasena: String
    ): Boolean {

        val datosSesion = sesion(context)

        val correo = datosSesion.getString(
            "correo",
            ""
        ) ?: ""

        if (
            !datosSesion.getBoolean("sesionActiva", false) ||
            correo.isBlank() ||
            correo == "usuario@fitlife.com" ||
            nuevaContrasena.length < 6 ||
            nuevaContrasena.isBlank() ||
            contrasenaActual == nuevaContrasena
        ) {
            return false
        }

        val usuario = obtenerUsuario(
            context,
            correo
        ) ?: return false

        if (
            !verificarContrasena(
                usuario,
                contrasenaActual
            )
        ) {
            return false
        }

        protegerContrasena(
            usuario,
            nuevaContrasena
        )

        return almacenamiento(context).edit()
            .putString(
                "usuario_$correo",
                usuario.toString()
            )
            .commit()
    }

    private fun guardarSesion(
        context: Context,
        nombre: String,
        correo: String
    ) {

        sesion(context).edit()
            .putString("nombre", nombre)
            .putString("correo", correo)
            .putBoolean("sesionActiva", true)
            .apply()
    }

    @Synchronized
    fun cerrarSesion(context: Context) {

        sesion(context).edit()
            .remove("nombre")
            .remove("correo")
            .putBoolean("sesionActiva", false)
            .apply()
    }
}
