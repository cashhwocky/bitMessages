package com.bitdroid.messages.rcs

import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.os.Handler
import android.os.IBinder
import android.os.Looper

/**
 * Explicit, user-initiated probe for a ROM-authorized Shannon client.
 * A matching Binder descriptor proves only local interface availability, not registration.
 * No Binder transaction IDs are guessed; no messages or provisioning requests are sent.
 */
class ShannonProbe(context: Context, private val report: (String) -> Unit) : AutoCloseable {
    private val app = context.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private var bound = false
    private var closed = false
    private val timeout = Runnable { finish("Connection timed out. RCS is unavailable.") }

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName, service: IBinder) {
            val descriptor = try {
                service.interfaceDescriptor
            } catch (_: Exception) {
                finish("Could not inspect the Binder interface.")
                return
            }
            finish(if (descriptor == CHAT_INTERFACE)
                "Chat interface verified. Network registration and messaging are not tested."
            else "Unexpected Binder interface. RCS remains unavailable.")
        }

        override fun onServiceDisconnected(name: ComponentName) =
            finish("Shannon disconnected.")

        override fun onNullBinding(name: ComponentName) =
            finish("Shannon returned no chat interface.")

        override fun onBindingDied(name: ComponentName) =
            finish("Shannon binding ended.")
    }

    /** Call only on the main thread, and only following explicit user interaction. */
    fun start() {
        if (closed || bound) return
        val role = app.getSystemService(RoleManager::class.java)
        if (role?.isRoleHeld(RoleManager.ROLE_SMS) != true) {
            finish("Set bitMessages as the default SMS app first.")
            return
        }
        val service = try {
            app.packageManager.getServiceInfo(COMPONENT, 0)
        } catch (_: PackageManager.NameNotFoundException) {
            finish("Shannon RCS service is not installed or visible.")
            return
        }
        if (!service.exported || !service.enabled || !service.applicationInfo.enabled) {
            finish("Shannon service is unavailable.")
            return
        }
        val required = listOfNotNull(service.permission, GSMA_PERMISSION).distinct()
        if (required.any { app.checkSelfPermission(it) != PackageManager.PERMISSION_GRANTED }) {
            finish("ROM authorization required. This APK cannot access Shannon's protected RCS interface.")
            return
        }
        report("Checking authorized chat interface…")
        try {
            bound = app.bindService(Intent(CHAT_INTERFACE).setComponent(COMPONENT),
                connection, Context.BIND_AUTO_CREATE)
            if (bound) handler.postDelayed(timeout, 5000L)
            else finish("Android refused the Shannon connection.")
        } catch (_: SecurityException) {
            finish("Android denied access to Shannon.")
        } catch (_: RuntimeException) {
            finish("Shannon could not be connected.")
        }
    }

    private fun finish(status: String) {
        if (closed) return
        close()
        report(status)
    }

    override fun close() {
        if (closed) return
        closed = true
        handler.removeCallbacks(timeout)
        if (bound) {
            bound = false
            try {
                app.unbindService(connection)
            } catch (_: IllegalArgumentException) {
                // The binding was already removed by Android.
            }
        }
    }

    companion object {
        private const val CHAT_INTERFACE = "com.gsma.services.rcs.chat.IChatService"
        private const val GSMA_PERMISSION = "com.gsma.services.permission.RCS"
        private val COMPONENT = ComponentName("com.shannon.rcsservice",
            "com.shannon.rcsservice.ShannonRcsService")
    }
}
