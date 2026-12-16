package app.sopadeletras.data

import java.security.KeyPairGenerator
import java.security.Signature
import java.util.Base64
import org.junit.Assert.*
import org.junit.Test

class BetaUpdateChannelTest {
    @Test fun onlyNewAuthenticVersionGrantsNotice() {
        val keys = KeyPairGenerator.getInstance("EC").apply { initialize(256) }.generateKeyPair()
        val signed = Signature.getInstance("SHA256withECDSA").run {
            initSign(keys.private)
            update("SOPA-A8-UPDATE-v1\n${BetaUpdateChannel.PACKAGE}\n34\n".toByteArray())
            Base64.getEncoder().encodeToString(sign())
        }
        val doc = """{"versionCode":34,"signature":"$signed"}"""
        val verify: (ByteArray, ByteArray) -> Boolean = { payload, bytes ->
            Signature.getInstance("SHA256withECDSA").run {
                initVerify(keys.public)
                update(payload)
                verify(bytes)
            }
        }
        assertEquals(34, BetaUpdateChannel.verifiedUpdate(doc, 33, verify))
        assertNull(BetaUpdateChannel.verifiedUpdate(doc, 34, verify))
        assertNull(BetaUpdateChannel.verifiedUpdate(doc.replace(":34", ":35"), 33, verify))
        assertNull(BetaUpdateChannel.verifiedUpdate(doc.replace("}", ",\"download\":\"http://invalid.test\"}"), 33, verify))
        assertNull(BetaUpdateChannel.verifiedUpdate("not a manifest", 33, verify))
        assertNull(BetaUpdateChannel.check("", "", "", 33))
    }

    @Test fun onlyCanonicalPrivateDriveFileEntryIsAllowed() {
        val good = "https://drive.google.com/file/d/abc_0123456789-xyz/view"
        assertNotNull(BetaUpdateChannel.downloadPage(good))
        assertNull(BetaUpdateChannel.downloadPage(good + "?next=https://invalid.test"))
        assertNull(BetaUpdateChannel.downloadPage(good.replace("drive.google.com", "drive.google.com.invalid.test")))
        assertNull(BetaUpdateChannel.downloadPage(good.replace("https:", "http:")))
        assertNull(BetaUpdateChannel.downloadPage(good.replace("drive.google.com", "me@drive.google.com")))
    }
}
