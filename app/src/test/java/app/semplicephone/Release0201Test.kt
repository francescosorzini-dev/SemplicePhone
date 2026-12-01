package app.semplicephone

import app.semplicephone.remote.PairLink
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.net.URLEncoder

class Release0201Test {
    private val key = java.util.Base64.getEncoder().encodeToString(ByteArray(32) { it.toByte() })
    private fun link(u: String) = "semplicephone://pair?u=" + URLEncoder.encode(u, "UTF-8") + "&k=" + URLEncoder.encode(key, "UTF-8")

    @Test fun pairLinkRefusesHttp() {
        // La sincronizzazione funziona solo in https: un portale http risulterebbe collegato ma muto.
        assertNull(PairLink.parse(link("http://example.com/semplicephone/?device={device}")))
        assertNull(PairLink.parse(link("HTTP://example.com/semplicephone/?device={device}")))
        assertNotNull(PairLink.parse(link("https://example.com/semplicephone/?device={device}")))
    }
}
