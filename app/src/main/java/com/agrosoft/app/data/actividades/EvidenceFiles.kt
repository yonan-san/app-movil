package com.agrosoft.app.data.actividades

import android.util.Base64
import java.io.File
import java.util.UUID

/** Fotos de las evidencias, guardadas como archivos del teléfono (no dentro de Room, por su tamaño). */
interface EvidenceFiles {
    /** Guarda la foto (ya comprimida) y devuelve el nombre del archivo. */
    fun save(bytes: ByteArray): String

    /** Guarda una imagen `data:image/...;base64,...` que llegó del servidor. */
    fun saveDataUrl(dataUrl: String): String?

    fun read(name: String): ByteArray?

    /** La foto como `data:image/jpeg;base64,...`, que es como la recibe el backend. */
    fun readDataUrl(name: String): String?

    fun delete(names: List<String>)
}

class DirectoryEvidenceFiles(private val dir: File) : EvidenceFiles {

    private fun fileOf(name: String) = File(dir, name.substringAfterLast('/'))

    override fun save(bytes: ByteArray): String {
        dir.mkdirs()
        val name = "${UUID.randomUUID()}.jpg"
        fileOf(name).writeBytes(bytes)
        return name
    }

    override fun saveDataUrl(dataUrl: String): String? {
        val encoded = dataUrl.substringAfter("base64,", missingDelimiterValue = "")
        if (encoded.isEmpty()) return null
        val bytes = runCatching { Base64.decode(encoded, Base64.DEFAULT) }.getOrNull() ?: return null
        return save(bytes)
    }

    override fun read(name: String): ByteArray? = fileOf(name).takeIf { it.exists() }?.readBytes()

    override fun readDataUrl(name: String): String? =
        read(name)?.let { "data:image/jpeg;base64," + Base64.encodeToString(it, Base64.NO_WRAP) }

    override fun delete(names: List<String>) {
        names.forEach { fileOf(it).delete() }
    }
}
