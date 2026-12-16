package app.sopadeletras.ui.components

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import app.sopadeletras.BuildConfig
import app.sopadeletras.data.BetaUpdateChannel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** Only mounted on the cover. Never interrupts a board or installs anything. */
@Composable
internal fun BetaUpdateNotice() {
    val context = LocalContext.current
    if (!BuildConfig.DEBUG || context.packageName != BetaUpdateChannel.PACKAGE ||
        BuildConfig.BETA_MANIFEST_URL.isBlank() || BuildConfig.BETA_MANIFEST_PUBLIC_KEY.isBlank()
    ) return
    val download = remember { BetaUpdateChannel.downloadPage(BuildConfig.BETA_DOWNLOAD_URL) } ?: return
    var update by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(download) {
        @Suppress("DEPRECATION")
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        @Suppress("DEPRECATION")
        val installed = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode else info.versionCode.toLong()
        update = withTimeoutOrNull(6500L) {
            withContext(Dispatchers.IO) {
                BetaUpdateChannel.check(BuildConfig.BETA_MANIFEST_URL, BuildConfig.BETA_MANIFEST_PUBLIC_KEY,
                    download.toString(), installed)
            }
        }
    }
    if (update != null) {
        AlertDialog(
            onDismissRequest = { update = null },
            title = { Text("Nueva versión de prueba") },
            text = { Text("Abre la descarga y confirma la actualización en Android. No desinstales la app.") },
            confirmButton = {
                TextButton(onClick = {
                    update = null
                    runCatching {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(download.toString()))
                            .addCategory(Intent.CATEGORY_BROWSABLE))
                    }
                }) { Text("Actualizar") }
            },
            dismissButton = { TextButton(onClick = { update = null }) { Text("Ahora no") } },
        )
    }
}
