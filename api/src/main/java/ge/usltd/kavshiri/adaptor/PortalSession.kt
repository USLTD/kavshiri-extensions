package ge.usltd.kavshiri.adaptor

import java.net.URI

/** Immutable attempt-local protocol state; called on both UI and WebView worker threads. */
interface PortalSession {
    fun protocol(): String
    fun allows(uri: URI?): Boolean
    fun stage(uri: URI?): String?

    /** Returns ready:<timer> or not-ready. */
    fun readinessScript(): String

    /** Returns clicked, not-clicked or error. */
    fun continueScript(fast: Boolean): String

    /** Returns connected, failed or empty. */
    fun statusScript(): String
}
