package com.brian.is_project_v100.feature.verification

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

@Composable
internal fun CapturarFoto(
    titulo: String, lista: Boolean, enabled: Boolean,
    onFoto: (ByteArray) -> Unit, onError: (String) -> Unit, onBusy: (Boolean) -> Unit
) {
    val context=LocalContext.current
    val scope=rememberCoroutineScope()
    var path by rememberSaveable { mutableStateOf<String?>(null) }
    val launcher=rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val file=path?.let(::File)
        path=null
        if (!success || file==null) {
            file?.delete()
            onBusy(false)
        } else {
            scope.launch {
                try {
                    val bytes=withContext(Dispatchers.IO) {
                        val bounds=BitmapFactory.Options().apply { inJustDecodeBounds=true }
                        BitmapFactory.decodeFile(file.absolutePath,bounds)
                        require(bounds.outWidth>0 && bounds.outHeight>0)
                        val options=BitmapFactory.Options().apply { inSampleSize=1 }
                        while (maxOf(bounds.outWidth,bounds.outHeight)/options.inSampleSize>2400) options.inSampleSize*=2
                        val bitmap=BitmapFactory.decodeFile(file.absolutePath,options) ?: error("Imagen no válida")
                        val rotation=when (ExifInterface(file.absolutePath).getAttributeInt(ExifInterface.TAG_ORIENTATION,ExifInterface.ORIENTATION_NORMAL)) {
                            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                            else -> 0f
                        }
                        val oriented=if (rotation==0f) bitmap else Bitmap.createBitmap(bitmap,0,0,bitmap.width,bitmap.height,Matrix().apply { postRotate(rotation) },true)
                        val output=ByteArrayOutputStream()
                        check(oriented.compress(Bitmap.CompressFormat.JPEG,90,output))
                        val result=output.toByteArray()
                        if (oriented!==bitmap) oriented.recycle()
                        bitmap.recycle()
                        require(result.size<=8*1024*1024)
                        result
                    }
                    onFoto(bytes)
                } catch (cancelled: kotlinx.coroutines.CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    onError("No se pudo preparar la fotografía. Intenta tomarla de nuevo.")
                } finally {
                    file.delete()
                    onBusy(false)
                }
            }
        }
    }
    OutlinedButton(onClick={
        try {
            val directory=File(context.cacheDir,"guard-captures").apply { mkdirs() }
            val file=File.createTempFile("evidencia-",".jpg",directory)
            path=file.absolutePath
            onBusy(true)
            launcher.launch(FileProvider.getUriForFile(context,context.packageName+".evidence",file))
        } catch (_: Exception) {
            path?.let { File(it).delete() };path=null
            onBusy(false)
            onError("No se pudo abrir la cámara. Revisa su permiso e intenta de nuevo.")
        }
    },enabled=enabled,modifier=Modifier.fillMaxWidth()) {
        Text(if (lista) "$titulo lista · repetir" else "Tomar $titulo")
    }
}
