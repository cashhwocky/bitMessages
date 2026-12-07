package com.bitdroid.messages.ui

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitdroid.messages.data.Message
import java.text.DateFormat
import java.util.Date

/** Only message identifiers are stored; no second copy of conversation content. */
internal object ChatBookmarks {
    private fun prefs(context: Context) = context.getSharedPreferences("chat_bookmarks", Context.MODE_PRIVATE)
    private fun id(m: Message) = "${m.threadId}:${m.key}:${m.date}"
    fun read(context: Context, threadId: Long): Set<String> =
        prefs(context).getStringSet(threadId.toString(), emptySet()).orEmpty().toSet()
    fun contains(keys: Set<String>, message: Message) = id(message) in keys
    fun save(context: Context, messages: List<Message>) {
        messages.groupBy { it.threadId }.forEach { (thread, rows) ->
            prefs(context).edit().putStringSet(thread.toString(), read(context, thread) + rows.map(::id)).apply()
        }
    }
    fun toggle(context: Context, m: Message): Set<String> {
        val keys = read(context, m.threadId).toMutableSet()
        if (!keys.remove(id(m))) keys.add(id(m))
        prefs(context).edit().putStringSet(m.threadId.toString(), keys).apply()
        return keys
    }
}

private enum class HubFilter(val label: String) { ALL("All"), SAVED("Saved"), MEDIA("Media"), LINKS("Links") }
private val linkPattern = Regex("https?://[^\\s]+", RegexOption.IGNORE_CASE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ChatHub(title: String, messages: List<Message>, onDismiss: () -> Unit, onJump: (Message) -> Unit) {
    val context = LocalContext.current
    val thread = messages.firstOrNull()?.threadId
    var saved by remember(thread) { mutableStateOf(thread?.let { ChatBookmarks.read(context, it) }.orEmpty()) }
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf(HubFilter.ALL) }
    val counts = remember(messages, saved) {
        listOf(messages.size, messages.count { ChatBookmarks.contains(saved, it) },
            messages.count { it.attachments.isNotEmpty() }, messages.count { linkPattern.containsMatchIn(it.body) })
    }
    val matches = remember(messages, saved, query, filter) {
        val q = query.trim()
        messages.asReversed().filter { m ->
            val pass = when (filter) {
                HubFilter.ALL -> true
                HubFilter.SAVED -> ChatBookmarks.contains(saved, m)
                HubFilter.MEDIA -> m.attachments.isNotEmpty()
                HubFilter.LINKS -> linkPattern.containsMatchIn(m.body)
            }
            pass && (q.isEmpty() || m.body.contains(q, ignoreCase = true) ||
                m.attachments.any { it.name?.contains(q, ignoreCase = true) == true })
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bit.SurfaceHigh,
        title = { Column {
            Text("Chat hub", color = Bit.Text, fontWeight = FontWeight.ExtraBold)
            Text(title, color = Bit.TextDim, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        } },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("${counts[0]} messages · ${counts[1]} saved · ${counts[2]} with media", color = Bit.TextDim, fontSize = 13.sp)
                OutlinedTextField(value = query, onValueChange = { query = it }, singleLine = true,
                    label = { Text("Find in conversation") }, modifier = Modifier.fillMaxWidth())
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(HubFilter.entries) { f ->
                        FilterChip(selected = filter == f, onClick = { filter = f },
                            label = { Text("${f.label} ${counts[f.ordinal]}") })
                    }
                }
                Text("${matches.size} results · tap to jump", color = Bit.TextDim, fontSize = 12.sp)
                if (matches.isEmpty()) Text("No matching messages.", color = Bit.TextDim)
                else LazyColumn(Modifier.fillMaxWidth().heightIn(max = 300.dp)) {
                    items(matches, key = { it.key }) { m ->
                        Row(Modifier.fillMaxWidth().clickable { onJump(m) }.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(if (m.outgoing) "You" else "Received", color = Bit.Accent, fontSize = 12.sp)
                                Text(m.body.ifBlank { m.attachments.joinToString { it.name ?: it.mimeType }.ifBlank { "Message" } },
                                    color = Bit.Text, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                Text(DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(m.date)),
                                    color = Bit.TextDim, fontSize = 11.sp)
                            }
                            val starred = ChatBookmarks.contains(saved, m)
                            IconButton(onClick = { saved = ChatBookmarks.toggle(context, m) }) {
                                Icon(if (starred) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    if (starred) "Remove saved message" else "Save message",
                                    tint = if (starred) Bit.Accent else Bit.TextDim)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
    )
}
