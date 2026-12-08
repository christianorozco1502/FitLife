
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

        if (existeUsuario(context, correoNormalizado)) {
            return false
        }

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

        val usuario = JSONObject().apply {

            put("nombre", nombre.trim())
            put("correo", correoNormalizado)
            put("algoritmo", algoritmo)
            put("iteraciones", iteraciones)

            put(
                "salt",
                Base64.encodeToString(salt, Base64.NO_WRAP)
            )

            put(
                "hash",
                Base64.encodeToString(hash, Base64.NO_WRAP)
            )
        }

        almacenamiento(context).edit()
            .putString(
                "usuario_$correoNormalizado",
                usuario.toString()
            )
            .apply()

        return true
    }

    fun iniciarSesion(
        context: Context,
        correo: String,
        contrasena: String
    ): Boolean {

        val correoNormalizado = normalizarCorreo(correo)

        if (correoNormalizado == "usuario@fitlife.com" &&
            contrasena == "123456"
        ) {

            guardarSesion(
                context,
                "Usuario FitLife",
                correoNormalizado
            )

            return true
        }

        val informacion = almacenamiento(context)
            .getString(
                "usuario_$correoNormalizado",
                null
            ) ?: return false

        val usuario = JSONObject(informacion)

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

        if (!MessageDigest.isEqual(hashGuardado, hashIngresado)) {
            return false
        }

        guardarSesion(
            context,
            usuario.getString("nombre"),
            usuario.getString("correo")
        )

        return true
    }

    private fun guardarSesion(
        context: Context,
        nombre: String,
        correo: String
    ) {

        val sesion = context.getSharedPreferences(
            "FitLife",
            Context.MODE_PRIVATE
        )

        sesion.edit()
            .putString("nombre", nombre)
            .putString("correo", correo)
            .putBoolean("sesionActiva", true)
            .apply()
    }

    fun cerrarSesion(context: Context) {

        val sesion = context.getSharedPreferences(
            "FitLife",
            Context.MODE_PRIVATE
        )

        sesion.edit()
            .remove("nombre")
            .remove("correo")
            .putBoolean("sesionActiva", false)
            .apply()
    }
}
