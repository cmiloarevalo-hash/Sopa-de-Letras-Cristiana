package app.sopadeletras.data

import java.net.URI
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import javax.net.ssl.HttpsURLConnection

internal object BetaUpdateChannel {
    const val PACKAGE = "app.sopadeletras.cristiana.a8prueba"
    private const val MAX_BYTES = 768
    private val manifestPath = Regex("/cmiloarevalo-hash/Sopa-de-Letras-Cristiana/beta-channel/version\\.json")
    private val downloadPath = Regex("/file/d/[A-Za-z0-9_-]{15,128}/view")
    private val envelope = Regex("""\{\s*"versionCode"\s*:\s*([1-9][0-9]{0,9})\s*,\s*"signature"\s*:\s*"([A-Za-z0-9+/=]{40,160})"\s*\}""")

    private fun trusted(value: String, host: String, path: Regex): URI? =
        runCatching { URI(value) }.getOrNull()?.takeIf {
            it.scheme == "https" && it.host == host && it.port == -1 &&
                it.rawUserInfo == null && it.rawQuery == null && it.rawFragment == null &&
                path.matches(it.rawPath.orEmpty())
        }

    fun downloadPage(url: String): URI? = trusted(url, "drive.google.com", downloadPath)

    fun verifiedUpdate(versionDocument: String, installed: Long, verifier: (ByteArray, ByteArray) -> Boolean): Int? {
        val fields = envelope.matchEntire(versionDocument.trim())?.groupValues ?: return null
        val code = fields[1].toIntOrNull()?.takeIf { it.toLong() > installed && it <= 2_100_000_000 } ?: return null
        return runCatching {
            val bytes = Base64.getDecoder().decode(fields[2])
            val signed = "SOPA-A8-UPDATE-v1\n$PACKAGE\n$code\n".toByteArray(Charsets.UTF_8)
            code.takeIf { verifier(signed, bytes) }
        }.getOrNull()
    }

    fun check(manifest: String, key: String, download: String, installed: Long): Int? {
        if (key.isBlank() || downloadPage(download) == null) return null
        val url = trusted(manifest, "raw.githubusercontent.com", manifestPath) ?: return null
        return runCatching {
            val publicKey = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(Base64.getDecoder().decode(key)))
            val connection = url.toURL().openConnection() as HttpsURLConnection
            try {
                connection.instanceFollowRedirects = false
                connection.connectTimeout = 2500
                connection.readTimeout = 2500
                connection.useCaches = false
                val started = System.nanoTime()
                if (connection.responseCode != 200) return null
                val bytes = ByteArray(MAX_BYTES + 1)
                val length = connection.inputStream.use { stream ->
                    var count = 0
                    while (count < bytes.size) {
                        if (System.nanoTime() - started > 5_000_000_000L) return null
                        val next = stream.read(bytes, count, bytes.size - count)
                        if (next < 0) break
                        count += next
                    }
                    count
                }
                if (length > MAX_BYTES) return null
                verifiedUpdate(String(bytes, 0, length, Charsets.UTF_8), installed) { payload, signature ->
                    Signature.getInstance("SHA256withECDSA").run {
                        initVerify(publicKey)
                        update(payload)
                        verify(signature)
                    }
                }
            } finally {
                connection.disconnect()
            }
        }.getOrNull()
    }
}
