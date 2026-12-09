package es.uam.esalud.dermascan

import androidx.compose.runtime.Composable

/**
 * Abrir la app de correo con un enlace mailto: (ver ResumenHistorial.kt).
 *
 * Cada plataforma lo hace a su manera (expect/actual, igual que BotonesFoto en Fotos.kt):
 *   - Android (Email.android.kt): Intent ACTION_SENDTO, abre Gmail u otra app de correo.
 *   - Escritorio (Email.jvm.kt): le pide al sistema operativo que abra el programa de
 *     correo por defecto, en un proceso aparte para que la app no se pueda cerrar.
 *   - Web (Email.js.kt y Email.wasmJs.kt): el navegador abre el enlace.
 *
 * Devuelve una función: le pasas el enlace y devuelve true si se ha podido abrir.
 * Nunca lanza excepciones: si algo falla devuelve false y la pantalla muestra un aviso.
 */
@Composable
expect fun rememberAbrirEmail(): (String) -> Boolean
