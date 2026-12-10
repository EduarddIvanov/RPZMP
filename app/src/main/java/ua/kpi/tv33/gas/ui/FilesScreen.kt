@file:OptIn(ExperimentalLayoutApi::class)

package ua.kpi.tv33.gas.ui

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import ua.kpi.tv33.gas.data.Attachment
import ua.kpi.tv33.gas.data.AttachmentKind
import ua.kpi.tv33.gas.data.PlantObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

@Composable
fun FilesScreen(vm: MonitorViewModel, s: MonitorState) {
    val context = LocalContext.current
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        vm.photoResult(ok)
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.addDocument(uri)
    }
    val list = s.attachments.filter { it.obj == s.plantObject }.sortedByDescending { it.createdAt }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionTitle("Об'єкт станції") }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PlantObject.values().forEach { o ->
                    val count = s.attachments.count { it.obj == o }
                    FilterChip(
                        selected = s.plantObject == o,
                        onClick = { vm.setObject(o) },
                        label = { Text("${o.title} ($count)") }
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    try {
                        camera.launch(vm.newPhotoUri())
                    } catch (e: ActivityNotFoundException) {
                        vm.photoResult(false)
                        vm.say("На пристрої немає застосунку камери")
                    }
                }) { Text("Зробити фото") }
                Button(onClick = { picker.launch(arrayOf("application/pdf", "image/*", "text/*", "*/*")) }) {
                    Text("Додати документ")
                }
            }
        }
        item { SectionTitle("Файли об'єкта: ${s.plantObject.title}") }
        if (list.isEmpty()) {
            item { Text("Фото і документів поки немає") }
        }
        items(list, key = { it.id }) { a ->
            AttachmentCard(
                a = a,
                thumb = { vm.thumbnail(a) },
                onOpen = {
                    try {
                        context.startActivity(vm.openIntent(a))
                    } catch (e: ActivityNotFoundException) {
                        vm.say("Немає застосунку для відкриття файлу")
                    }
                },
                onDelete = { vm.deleteAttachment(a) }
            )
        }
        item { Text("", modifier = Modifier.padding(16.dp)) }
    }
}

@Composable
private fun AttachmentCard(
    a: Attachment,
    thumb: suspend () -> ImageBitmap?,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            val kind = if (a.kind == AttachmentKind.PHOTO) "Фото" else "Документ"
            Text("$kind: ${a.name}", style = MaterialTheme.typography.titleMedium)
            Text(dateFormat.format(Date(a.createdAt)))
            if (a.kind == AttachmentKind.PHOTO) {
                val bitmap by produceState<ImageBitmap?>(null, a.id) { value = thumb() }
                bitmap?.let {
                    Image(
                        bitmap = it,
                        contentDescription = a.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(180.dp).padding(vertical = 6.dp)
                    )
                }
            }
            Row {
                TextButton(onClick = onOpen) { Text("Відкрити") }
                TextButton(onClick = onDelete) { Text("Видалити") }
            }
        }
    }
}
