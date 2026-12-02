package com.armsx2.ui.emulation

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import com.armsx2.runtime.MainActivityRuntime
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CellionLogProvider : FileProvider()

/** Snapshot of the native session log, without stopping the running game. */
object CellionLogExport {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val busy = AtomicBoolean(false)
    private val portuguese get() = Locale.getDefault().language == "pt"
    val label get() = if (portuguese) "Exportar log do jogo" else "Export game log"

    fun share(context: Context) {
        val app = context.applicationContext
        if (!busy.compareAndSet(false, true)) return
        scope.launch {
            try {
                val snapshot = withContext(Dispatchers.IO) {
                    val root = MainActivityRuntime.assetCopyRoot(app)
                    val source = File(root, "cache/ARMSX3.log")
                    if (!source.isFile || source.length() == 0L)
                        throw IOException("Native session log is not available")
                    val dir = File(app.cacheDir, "cellion-log-exports")
                    if (!dir.isDirectory && !dir.mkdirs()) throw IOException("Cannot create export folder")
                    val cutoff = System.currentTimeMillis() - 24L * 60 * 60 * 1000
                    dir.listFiles()?.filter { it.isFile && it.lastModified() < cutoff }?.forEach { it.delete() }
                    val stamp = SimpleDateFormat("yyyyMMdd-HHmmss-SSS", Locale.US).format(Date())
                    val dest = File(dir, "cellion-session-$stamp.log")
                    try {
                        source.inputStream().buffered().use { input ->
                            var remaining = source.length()
                            dest.outputStream().buffered().use { output ->
                                val buffer = ByteArray(64 * 1024)
                                while (remaining > 0) {
                                    val count = input.read(buffer, 0, minOf(remaining, buffer.size.toLong()).toInt())
                                    if (count < 0) break
                                    output.write(buffer, 0, count)
                                    remaining -= count
                                }
                            }
                        }
                        if (dest.length() == 0L) throw IOException("Empty session log")
                        dest
                    } catch (e: Exception) {
                        dest.delete()
                        throw e
                    }
                }
                val uri = FileProvider.getUriForFile(app, "${app.packageName}.cellionlogs", snapshot)
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    clipData = ClipData.newRawUri(snapshot.name, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                app.startActivity(Intent.createChooser(send, label).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            } catch (e: Exception) {
                android.util.Log.w("Cellion", "Log export failed", e)
                Toast.makeText(app, if (portuguese) "Não foi possível exportar o log da sessão." else "Could not export the session log.", Toast.LENGTH_LONG).show()
            } finally {
                busy.set(false)
            }
        }
    }
}
