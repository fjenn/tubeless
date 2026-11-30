package app.tubeless.engine

/**
 * The desktop updater's pure parts (checked by desktop UpdateCheck.kt): which release file is this
 * system's, and the SHA-256 it must have (SHA256SUMS in the release, cross-checked with GitHub's own digest).
 */
object UpdateFiles {
    /** how this copy of the app was installed, which decides the file and how it is replaced */
    enum class Kind { MAC_APP, WIN_MSI, APPIMAGE, DEB, NONE }

    /** "<sha256>  <name>" (or "<sha256> *<name>", sha256sum's binary mark) lines → name to lower-case hex */
    fun parseSums(text: String): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        for (raw in text.replace("\r", "").lines()) {
            val line = raw.trim()
            val m = SUM.matchEntire(line) ?: continue
            out[m.groupValues[2].trim().removePrefix("./")] = m.groupValues[1].lowercase()
        }
        return out
    }
    private val SUM = Regex("""([0-9a-fA-F]{64})\s+\*?(.+)""")

    /** linux arch names as the release files have them: x86_64 / aarch64 (AppImage), amd64 / arm64 (deb) */
    private fun arm(arch: String) = arch.lowercase().let { it == "aarch64" || it == "arm64" }

    /** whether release file [name] is the one for [kind] on [arch] (System os.arch) */
    fun matches(name: String, kind: Kind, arch: String): Boolean = when (kind) {
        Kind.MAC_APP -> name.endsWith("-mac-universal.dmg")
        Kind.WIN_MSI -> name.endsWith(".msi") && !name.contains("arm64", ignoreCase = true)
        Kind.APPIMAGE -> name.endsWith(if (arm(arch)) "-linux-aarch64.AppImage" else "-linux-x86_64.AppImage")
        Kind.DEB -> name.endsWith(if (arm(arch)) "-linux-arm64.deb" else "-linux-amd64.deb")
        Kind.NONE -> false
    }

    /**
     * This system's file among [names]: the versioned name first ("Tubeless-1.0.4-mac-universal.dmg"
     * rather than the stable-name copy "Tubeless-mac-universal.dmg"), null when the release has none.
     */
    fun pick(names: List<String>, kind: Kind, arch: String): String? {
        val all = names.filter { matches(it, kind, arch) }
        return all.firstOrNull { VERSIONED.containsMatchIn(it) } ?: all.firstOrNull()
    }
    private val VERSIONED = Regex("""-\d+\.\d+""")

    /**
     * The SHA-256 [name] must have: its SHA256SUMS line and GitHub's digest ("sha256:<hex>") must agree when
     * both are there; one of them alone is enough. Null (don't install) when there is none or they disagree.
     */
    fun expectedSha(name: String, sums: Map<String, String>?, digest: String?): String? {
        val a = sums?.get(name)?.lowercase()
        val b = digest?.takeIf { it.startsWith("sha256:") }?.removePrefix("sha256:")?.lowercase()?.takeIf { it.length == 64 }
        return when {
            a != null && b != null -> a.takeIf { it == b }
            else -> a ?: b
        }
    }
}
