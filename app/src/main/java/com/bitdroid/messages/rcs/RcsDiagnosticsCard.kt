package com.bitdroid.messages.rcs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bitdroid.messages.ui.Bit

@Composable
fun RcsDiagnosticsCard() {
    val context = LocalContext.current
    var probe by remember { mutableStateOf<ShannonProbe?>(null) }
    var status by remember { mutableStateOf("Not checked") }
    var readiness by remember { mutableStateOf<List<String>>(emptyList()) }
    DisposableEffect(Unit) {
        onDispose { probe?.close() }
    }
    Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)) {
        Text("Native RCS diagnostics", color = Bit.Text, fontSize = 17.sp)
        Text("Experimental · No Google Messages dependency. SMS/MMS is unchanged.",
            color = Bit.TextDim, fontSize = 14.sp)
        readiness.forEach { Text(it, color = Bit.TextDim, fontSize = 14.sp) }
        Text(status, color = Bit.Text, fontSize = 14.sp)
        TextButton(onClick = {
            readiness = PixelRcsReadiness.inspect(context)
            probe?.close()
            val next = ShannonProbe(context) { status = it }
            probe = next
            next.start()
        }) { Text("Check Shannon connection") }
        Text("Read receipts, typing indicators and reactions are planned. RCS sending is not enabled.",
            color = Bit.TextDim, fontSize = 13.sp)
    }
}
