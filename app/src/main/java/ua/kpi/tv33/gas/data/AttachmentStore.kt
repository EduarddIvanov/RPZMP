package ua.kpi.tv33.gas.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

// Об'єкти станції, до яких прив'язуються фото і документи
enum class PlantObject(val title: String) {
    TURBINE("Газова турбіна"),
    GENERATOR("Генератор"),
    HEAT_RECOVERY("Котел-утилізатор"),
    GAS_STATION("Газорозподільна станція")
}

enum class AttachmentKind { PHOTO, DOCUMENT }

data class Attachment(
    val id: String,
    val obj: PlantObject,
    val kind: AttachmentKind,
    val name: String,
    val file: String,
    val createdAt: Long
)

class AttachmentStore(private val context: Context) {
    private val dir = File(context.filesDir, "attachments").apply { mkdirs() }
    private val index = File(context.filesDir, "attachments.json")

    fun load(): List<Attachment> {
        if (!index.exists()) return emptyList()
        return try {
            val arr = JSONArray(index.readText())
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Attachment(
                    id = o.getString("id"),
                    obj = PlantObject.valueOf(o.getString("object")),
                    kind = AttachmentKind.valueOf(o.getString("kind")),
                    name = o.getString("name"),
                    file = o.getString("file"),
                    createdAt = o.getLong("createdAt")
                )
            }.filter { fileOf(it).exists() }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun save(list: List<Attachment>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("object", it.obj.name)
                    .put("kind", it.kind.name)
                    .put("name", it.name)
                    .put("file", it.file)
                    .put("createdAt", it.createdAt)
            )
        }
        index.writeText(arr.toString())
    }

    fun fileOf(a: Attachment) = File(dir, a.file)

    fun uriOf(file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.files", file)

    // порожній файл, у який камера запише знімок
    fun newPhotoFile(): File = File(dir, "photo_${System.currentTimeMillis()}.jpg")

    fun addPhoto(file: File, obj: PlantObject): Attachment? {
        if (!file.exists() || file.length() == 0L) return null
        return add(Attachment(file.nameWithoutExtension, obj, AttachmentKind.PHOTO, file.name, file.name, System.currentTimeMillis()))
    }

    fun addDocument(uri: Uri, obj: PlantObject): Attachment? {
        val name = displayName(uri) ?: "document_${System.currentTimeMillis()}"
        val target = File(dir, "doc_${System.currentTimeMillis()}_${name.replace(Regex("[^\\w.\\-]"), "_")}")
        val input = context.contentResolver.openInputStream(uri) ?: return null
        input.use { src -> target.outputStream().use { src.copyTo(it) } }
        return add(Attachment(target.nameWithoutExtension, obj, AttachmentKind.DOCUMENT, name, target.name, System.currentTimeMillis()))
    }

    private fun add(a: Attachment): Attachment {
        save(load() + a)
        return a
    }

    fun delete(a: Attachment) {
        fileOf(a).delete()
        save(load().filter { it.id != a.id })
    }

    private fun displayName(uri: Uri): String? =
        context.contentResolver.query(uri, null, null, null, null)?.use { c ->
            val col = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (col >= 0 && c.moveToFirst()) c.getString(col) else null
        }

    // зменшене зображення для списку, щоб не завантажувати фото повного розміру
    fun thumbnail(a: Attachment, size: Int = 320): Bitmap? {
        val file = fileOf(a)
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, bounds)
        if (bounds.outWidth <= 0) return null
        var sample = 1
        while (bounds.outWidth / sample > size * 2) sample *= 2
        return BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample })
    }
}
