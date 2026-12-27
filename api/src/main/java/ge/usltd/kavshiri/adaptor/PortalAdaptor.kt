package ge.usltd.kavshiri.adaptor

import java.net.URI

/** Stable names belong to the extension. The host only interprets execution capabilities. */
data class LoginMode(
    val name: String,
    val label: String,
    val icon: String,
    val visibleOnly: Boolean = false,
    val fast: Boolean = false
)

interface PortalAdaptor {
    val modes: List<LoginMode>
    val portalHost: String
    fun id(): String
    fun displayName(): String
    fun apiVersion(): Int
    fun matchesNetwork(ssid: String?, open: Boolean): Boolean
    fun isPortal(uri: URI?): Boolean
    fun openSession(redirect: URI?, mode: LoginMode): PortalSession

    companion object {
        const val API_VERSION = 1
    }
}
