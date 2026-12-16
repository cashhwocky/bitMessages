package com.bitdroid.messages.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.view.HapticFeedbackConstants

// Original 5x7 dot alphabet; no external typeface or assets.
private val dotGlyph = mapOf(
    'P' to "11110/10001/10001/11110/10000/10000/10000",
    'M' to "10001/11011/10101/10101/10001/10001/10001",
    'C' to "01110/10001/10000/10000/10000/10001/01110",
    'K' to "10001/10010/10100/11000/10100/10010/10001",
    'U' to "10001/10001/10001/10001/10001/10001/01110",
    'h' to "10000/10000/10110/11001/10001/10001/10001",
    'o' to "00000/00000/01110/10001/10001/10001/01110",
    'n' to "00000/00000/10110/11001/10001/10001/10001",
    'e' to "00000/00000/01110/10001/11111/10000/01110",
    's' to "00000/00000/01111/10000/01110/00001/11110",
    'a' to "00000/00000/01110/00001/01111/10001/01111",
    'g' to "00000/00000/01111/10001/10001/01111/00001/01110",
    't' to "00100/00100/11111/00100/00100/00100/00011",
    'c' to "00000/00000/01111/10000/10000/10000/01111",
    'y' to "00000/00000/10001/10001/10001/01111/00001/01110",
    'p' to "00000/00000/11110/10001/10001/11110/10000/10000",
    'd' to "00001/00001/01111/10001/10001/10001/01111",
    'r' to "00000/00000/10111/11000/10000/10000/10000",
    'u' to "00000/00000/10001/10001/10001/10011/01101"
)
@Composable
fun NothingTitle(text: String, modifier: Modifier = Modifier.fillMaxWidth(), height: Dp = 48.dp) {
    val ink = Bit.Text
    Canvas(modifier.height(height).semantics { contentDescription = text }) {
        val unit = minOf(size.height / 8f, size.width / (text.length * 6f - 1f).coerceAtLeast(1f))
        text.forEachIndexed { i, ch ->
            dotGlyph[ch]?.split('/')?.forEachIndexed { y, line ->
                line.forEachIndexed { x, cell ->
                    if (cell == '1') drawCircle(ink, unit * 0.38f, Offset((i * 6 + x + .5f) * unit, (y + .5f) * unit))
                }
            }
        }
    }
}
@Composable
fun NothingDock(selected: Int, labels: List<String>, icons: List<ImageVector>, actionIcon: ImageVector,
    actionLabel: String, onAction: () -> Unit, onSelect: (Int) -> Unit, searching: Boolean,
    onSearch: () -> Unit, modifier: Modifier = Modifier, searchContent: @Composable () -> Unit) {
    val view = LocalView.current
    val currentSelect by rememberUpdatedState(onSelect)
    val current by rememberUpdatedState(selected)
    val dark = Color(0xFF1C1C1C)
    val edge = Color(0xFF383838)
    Row(modifier.fillMaxWidth().imePadding().navigationBarsPadding().padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(54.dp).clip(CircleShape).background(dark).border(1.dp, edge, CircleShape).clickable(onClick = onAction),
            contentAlignment = Alignment.Center) { Icon(actionIcon, actionLabel, tint = Color.White) }
        if (searching) {
            Box(Modifier.weight(1f).height(54.dp).clip(CircleShape).background(dark).padding(horizontal = 16.dp), contentAlignment = Alignment.CenterStart) { searchContent() }
        } else BoxWithConstraints(Modifier.weight(1f).height(54.dp).clip(CircleShape).background(dark).border(1.dp, edge, CircleShape).padding(4.dp)) {
            val width = maxWidth
            var drag by remember { mutableStateOf<Float?>(null) }
            val x by animateFloatAsState(drag ?: selected.toFloat(), spring(dampingRatio = 0.8f, stiffness = 450f), label = "dock")
            Box(Modifier.offset(x = width * (0.36f * x)).width(width * .64f).fillMaxHeight().clip(CircleShape).background(Color.Black))
            Row(Modifier.fillMaxSize().pointerInput(Unit) {
                detectHorizontalDragGestures(onDragStart = { drag = current.toFloat() },
                    onDragCancel = { drag = null },
                    onDragEnd = {
                        val target = if ((drag ?: current.toFloat()) >= .5f) 1 else 0
                        drag = null
                        if (target != current) { view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK); currentSelect(target) }
                    }) { change, dx ->
                    change.consume()
                    drag = ((drag ?: current.toFloat()) + dx / (size.width * .36f).coerceAtLeast(1f)).coerceIn(0f, 1f)
                }
            }) {
                labels.forEachIndexed { i, label ->
                    val active = if (drag != null) (if (x >= .5f) 1 else 0) == i else selected == i
                    Row(Modifier.weight(if (active) 1.8f else 1f).fillMaxHeight().clip(CircleShape).clickable { currentSelect(i) },
                        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(icons[i], label, tint = Color.White, modifier = Modifier.size(21.dp))
                        if (active) { Spacer(Modifier.width(5.dp)); Text(label, color = Color.White, fontFamily = Body, fontSize = 12.sp, maxLines = 1) }
                    }
                }
            }
        }
        Box(Modifier.size(54.dp).clip(CircleShape).background(dark).border(1.dp, edge, CircleShape).clickable(onClick = onSearch),
            contentAlignment = Alignment.Center) { Icon(if (searching) Icons.Rounded.Close else Icons.Rounded.Search, if (searching) "Close search" else "Search", tint = Color.White) }
    }
}

@Composable
fun NothingIntro(onFinish: (Boolean) -> Unit) {
    var page by remember { mutableStateOf(0) }
    val title = listOf("A place for conversations", "Your favorite people", "Make it yours")
    val body = listOf("A quiet interface for the messages you use every day.", "Keep up to six conversations close at hand.", "bitHome is the default style. You can change your appearance any time in Settings.")
    Column(Modifier.fillMaxSize().background(Bit.Black).statusBarsPadding().navigationBarsPadding().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(Bit.Surface).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(Modifier.fillMaxWidth().height(204.dp).clip(RoundedCornerShape(24.dp)).background(Bit.Black),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                if (page == 1) {
                    repeat(2) { row -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        repeat(3) { col -> Box(Modifier.size(48.dp).clip(CircleShape).background(Bit.Raised), contentAlignment = Alignment.Center) {
                            Text(listOf("J","M","S","T","A","C")[row*3+col], color = Bit.Text, fontSize = 20.sp)
                        } }
                    }; Spacer(Modifier.height(12.dp)) }
                } else {
                    Text("Messages", modifier = Modifier.padding(horizontal = 18.dp).fillMaxWidth(), fontFamily = Body, fontSize = 32.sp, fontWeight = FontWeight.SemiBold, color = Bit.Text)
                    Spacer(Modifier.height(24.dp))
                    Box(Modifier.width(128.dp).height(48.dp).clip(CircleShape).background(Bit.SurfaceHigh), contentAlignment = Alignment.Center) { Text(if (page == 0) "Inbox" else "Settings", color = Bit.Text) }
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(title[page], fontSize = 22.sp, fontFamily = Body, color = Bit.Text, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            Text(body[page], fontSize = 15.sp, color = Bit.TextDim, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
        }
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { repeat(3) { Box(Modifier.size(6.dp).clip(CircleShape).background(if (it == page) Bit.Text else Bit.Outline)) } }
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (page > 0) TextButton(onClick = { page-- }) { Text("Back", color = Bit.Text) }
            Button(onClick = { if (page < 2) page++ else onFinish(false) }) { Text(if (page == 2) "Get started" else "Continue", fontFamily = Body, color = Bit.OnAccent) }
        }
        if (page < 2) TextButton(onClick = { onFinish(false) }) { Text("Skip introduction", color = Bit.TextDim) }
    }
}
