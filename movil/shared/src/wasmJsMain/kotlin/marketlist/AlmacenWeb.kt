package marketlist

import marketlist.datos.Almacen
import marketlist.ui.ahora

@OptIn(ExperimentalWasmJsInterop::class)
private fun leerClave(clave: String): String? = js("localStorage.getItem(clave)")

@OptIn(ExperimentalWasmJsInterop::class)
private fun guardarClave(clave: String, texto: String): Unit = js("{ localStorage.setItem(clave, texto); }")

/** Almacenamiento del navegador. El prefijo evita choques con otras webs del mismo dominio. */
class AlmacenWeb : Almacen {
    override fun leer(): String? = leerClave("marketlist.datos")
    override fun guardar(texto: String) = guardarClave("marketlist.datos", texto)
    override fun apartar(texto: String) = guardarClave("marketlist.apartado.${ahora()}", texto)
}
