package com.brian.is_project_v100.feature.scanner

import android.util.Log
import androidx.annotation.OptIn
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Vista de la cámara trasera que lee solo códigos QR (CameraX + ML Kit). Llama a [onCodigoLeido]
 * una sola vez: después del primer código deja de analizar imágenes. Para leer otro, la pantalla
 * vuelve a mostrar este componente (se crea de nuevo).
 */
@OptIn(ExperimentalGetImage::class)
@Composable
fun CamaraQr(
    onCodigoLeido: (String) -> Unit,
    onErrorCamara: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val alLeer by rememberUpdatedState(onCodigoLeido)
    val alFallar by rememberUpdatedState(onErrorCamara)

    val previewView = remember {
        PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
    }

    DisposableEffect(lifecycleOwner) {
        val ejecutor = Executors.newSingleThreadExecutor()
        val lector = BarcodeScanning.getClient(
            BarcodeScannerOptions.Builder().setBarcodeFormats(Barcode.FORMAT_QR_CODE).build()
        )
        val yaLeyo = AtomicBoolean(false)
        val futuroProveedor = ProcessCameraProvider.getInstance(context)
        var proveedor: ProcessCameraProvider? = null

        futuroProveedor.addListener({
            try {
                val camara = futuroProveedor.get().also { proveedor = it }
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                val analisis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()

                analisis.setAnalyzer(ejecutor) { imagen ->
                    val media = imagen.image
                    if (media == null || yaLeyo.get()) {
                        imagen.close()
                        return@setAnalyzer
                    }
                    lector.process(InputImage.fromMediaImage(media, imagen.imageInfo.rotationDegrees))
                        .addOnSuccessListener { codigos ->
                            // Los listeners de ML Kit corren en el hilo principal.
                            val valor = codigos.firstNotNullOfOrNull { it.rawValue?.takeIf(String::isNotBlank) }
                            if (valor != null && yaLeyo.compareAndSet(false, true)) {
                                camara.unbind(analisis)
                                alLeer(valor)
                            }
                        }
                        .addOnCompleteListener { imagen.close() }
                }

                camara.unbindAll()
                camara.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analisis)
            } catch (e: Exception) {
                Log.e("CamaraQr", "No se pudo abrir la cámara", e)
                alFallar()
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            proveedor?.unbindAll()
            lector.close()
            ejecutor.shutdown()
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
}
