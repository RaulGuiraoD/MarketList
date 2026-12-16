@file:OptIn(ExperimentalWasmJsInterop::class)

package marketlist.ui

import androidx.compose.runtime.Composable

// El campo se añade a la página porque Safari puede descartar los que no están en ella.
private fun abrirSelector(lado: Int, alElegir: (String?) -> Unit): Unit = js(
    """{
        const campo = document.createElement('input');
        campo.type = 'file';
        campo.accept = 'image/*';
        campo.style.display = 'none';
        document.body.appendChild(campo);
        campo.addEventListener('cancel', () => campo.remove());
        campo.addEventListener('change', async () => {
            const archivo = campo.files[0];
            campo.remove();
            if (!archivo) return;
            const url = URL.createObjectURL(archivo);
            try {
                const imagen = new Image();
                imagen.src = url;
                await imagen.decode();
                const corte = Math.min(imagen.naturalWidth, imagen.naturalHeight);
                const lienzo = document.createElement('canvas');
                lienzo.width = lienzo.height = lado;
                lienzo.getContext('2d').drawImage(
                    imagen, (imagen.naturalWidth - corte) / 2, (imagen.naturalHeight - corte) / 2, corte, corte, 0, 0, lado, lado);
                alElegir(lienzo.toDataURL('image/jpeg', 0.85).split(',')[1]);
            } catch (error) {
                alElegir(null);
            } finally {
                URL.revokeObjectURL(url);
            }
        });
        campo.click();
    }""",
)

@Composable
actual fun rememberSelectorDeFoto(alElegir: (String?) -> Unit): () -> Unit = { abrirSelector(LADO_FOTO, alElegir) }
