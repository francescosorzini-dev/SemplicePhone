package app.semplicephone

import app.semplicephone.data.ConfigRepository
import app.semplicephone.model.LauncherConfig
import app.semplicephone.model.PhoneConfig
import app.semplicephone.remote.PairLink
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URLEncoder

class Release0200Test {
    private val key = java.util.Base64.getEncoder().encodeToString(ByteArray(32) { it.toByte() })
    private fun link(u: String, k: String = key) =
        "semplicephone://pair?u=" + URLEncoder.encode(u, "UTF-8") + "&k=" + URLEncoder.encode(k, "UTF-8")

    @Test fun pairLinkFromPortalIsAccepted() {
        val t = PairLink.parse(link("https://example.com/semplicephone/index.php?device={device}"))!!
        assertEquals("https://example.com/semplicephone/index.php?device={device}", t.url)
        assertEquals(key, t.key)
        assertEquals("example.com", t.host)
    }

    @Test fun badPairLinksAreRefused() {
        assertNull(PairLink.parse(null))
        assertNull(PairLink.parse("https://example.com/?pair"))
        assertNull("senza {device}", PairLink.parse(link("https://example.com/semplicephone/")))
        assertNull("schema non web", PairLink.parse(link("file:///sdcard/x?device={device}")))
        assertNull("javascript", PairLink.parse(link("javascript:alert(1)//{device}")))
        assertNull("chiave corta", PairLink.parse(link("https://example.com/?device={device}", "AAAA")))
        assertNull("chiave non base64", PairLink.parse(link("https://example.com/?device={device}", "@@@")))
        assertNull("senza chiave", PairLink.parse("semplicephone://pair?u=" + URLEncoder.encode("https://example.com/?device={device}", "UTF-8")))
    }

    @Test fun uppercaseIsOffByDefaultAndRoundTrips() {
        assertFalse(PhoneConfig().uppercase)
        val j = ConfigRepository.json
        val c = LauncherConfig(phone = PhoneConfig(uppercase = true))
        assertTrue(j.decodeFromString(LauncherConfig.serializer(), j.encodeToString(LauncherConfig.serializer(), c)).phone.uppercase)
    }
}
