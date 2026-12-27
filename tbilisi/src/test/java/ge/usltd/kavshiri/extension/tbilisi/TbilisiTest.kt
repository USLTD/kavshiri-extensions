package ge.usltd.kavshiri.extension.tbilisi

import java.net.URI
import org.junit.Test
import org.junit.Assert.*

class TbilisiTest {
    private val a = Tbilisi()
    private fun u(s: String) = URI.create(s)
    private fun session(uri: URI) = a.openSession(uri, a.modes.first())

    @Test fun matchAndModes() {
        assertTrue(a.matchesNetwork("Tbilisi Loves You", true))
        assertFalse(a.matchesNetwork("Tbilisi Loves You", false))
        assertFalse(a.matchesNetwork("Other", true))
        assertEquals(listOf("normal","fast","visible"), a.modes.map { it.name })
        assertTrue(a.modes[2].visibleOnly)
        assertTrue(a.modes[1].fast)
    }

    @Test fun sessionIsolation() {
        val root = "http://delta-comm.connect/"
        val first = session(u("${root}?ga_ssid=Tbilisi%20Loves%20You&ga_srvr=10.1.2.3&ga_nas_id=CNP-1234"))
        val second = session(u("${root}?ga_ssid=Tbilisi+Loves+You&ga_srvr=10.1.2.4&ga_nas_id=custom&ap_loc="))

        assertEquals("Cambium", first.protocol())
        assertTrue("POST controller", first.allows(u("http://10.1.2.3:880/cgi-bin/hotspot_login.cgi")))
        assertTrue("GET controller", second.allows(u("http://10.1.2.4:880/cgi-bin/hotspot_login.cgi?fixture=1")))
        assertFalse("Session isolation", first.allows(u("http://10.1.2.4:880/cgi-bin/hotspot_login.cgi")))
        assertFalse("Unexpected path", first.allows(u("http://10.1.2.3:880/other")))
        assertFalse("Unexpected port", first.allows(u("http://10.1.2.3:80/cgi-bin/hotspot_login.cgi")))
        assertFalse("Origin suffix", first.allows(u("http://delta-comm.connect.evil.example/")))
        assertFalse("User info", first.allows(u("http://fake@delta-comm.connect/")))
        assertEquals("portal verification", first.stage(u("${root}connect/check/123")))
        assertFalse("Normal preserves countdown", first.continueScript(false).contains("connect.timer=0"))
    }

    @Test(expected = UnsupportedOperationException::class)
    fun rejectsCiscoStyleWebAuth() {
        session(u("http://delta-comm.connect/?wlan=Tbilisi%20Loves%20You&switch_url=http://2.2.2.2/login.html"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsPublicControllerIp() {
        session(u("http://delta-comm.connect/?ga_ssid=Tbilisi%20Loves%20You&ga_srvr=8.8.8.8"))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDuplicateQueryParameter() {
        session(u("http://delta-comm.connect/?ga_ssid=Tbilisi%20Loves%20You&ga_srvr=10.1.2.3&ga_srvr=10.1.2.4"))
    }

}
