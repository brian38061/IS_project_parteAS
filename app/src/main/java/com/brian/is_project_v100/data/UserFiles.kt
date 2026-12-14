package com.brian.is_project_v100.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import java.io.ByteArrayOutputStream

fun leerAdjunto(context: Context, uri: Uri): ArchivoAdjunto {
    val resolver = context.contentResolver
    val nombre = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
        if (it.moveToFirst()) it.getString(0) else null
    } ?: "documento"
    val mime = resolver.getType(uri) ?: "application/octet-stream"
    val bytes = resolver.openInputStream(uri)?.use { input ->
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var count = input.read(buffer)
        while (count != -1) {
            require(output.size() + count <= 8 * 1024 * 1024) { "Cada archivo debe ocupar como máximo 8 MB" }
            output.write(buffer, 0, count)
            count = input.read(buffer)
        }
        output.toByteArray()
    } ?: error("No se pudo abrir el archivo")
    return ArchivoAdjunto(nombre, mime, bytes)
}
