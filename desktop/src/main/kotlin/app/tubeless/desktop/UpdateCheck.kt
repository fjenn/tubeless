package app.tubeless.desktop

import app.tubeless.engine.Remote
import app.tubeless.engine.UpdateFiles
import app.tubeless.engine.UpdateFiles.Kind
import kotlinx.coroutines.runBlocking
import java.io.File
import java.nio.file.Files
import kotlin.system.exitProcess

/**
 * Offline checks of the updater (AutoUpdate.kt, engine/UpdateFiles.kt): SHA256SUMS, which file is whose,
 * version order, the test feed, a resumed download, and the swap script on throwaway folders.
 * ./gradlew :desktop:updateCheck
 */
fun main() {
    var failed = 0
    var passed = 0
    fun check(name: String, ok: Boolean, detail: () -> String = { "" }) {
        if (ok) passed++ else { failed++; println("FAIL $name ${detail()}") }
    }

    // ---- SHA256SUMS (v1.0.3's, as published), CRLF, sha256sum's binary mark, junk lines
    val a = "e80b3ea274313d8427fb3ff18e7f6dc2fef2c09f11cf963d6dc672755deb176f"
    val b = "642defe5383c9653d8796d5a502a8ddb8406adc122251b5d3b2c2beb89c58934"
    val sums = UpdateFiles.parseSums(
        "$a  Tubeless-1.0.3-mac-universal.dmg\r\n${b.uppercase()} *Tubeless-1.0.3-linux-x86_64.AppImage\n# comment\n\nnot a line\n$a  ./Tubeless-mac-universal.dmg\n",
    )
    check("sums count", sums.size == 3) { sums.toString() }
    check("sums plain", sums["Tubeless-1.0.3-mac-universal.dmg"] == a)
    check("sums binary mark + upper case", sums["Tubeless-1.0.3-linux-x86_64.AppImage"] == b)
    check("sums ./ prefix", sums["Tubeless-mac-universal.dmg"] == a)

    // ---- expected SHA: both must agree, one is enough, none or a bad digest is not
    val n = "Tubeless-1.0.3-mac-universal.dmg"
    check("sha both agree", UpdateFiles.expectedSha(n, sums, "sha256:$a") == a)
    check("sha disagree", UpdateFiles.expectedSha(n, sums, "sha256:$b") == null)
    check("sha only sums", UpdateFiles.expectedSha(n, sums, null) == a)
    check("sha only digest", UpdateFiles.expectedSha(n, null, "sha256:${a.uppercase()}") == a)
    check("sha none", UpdateFiles.expectedSha("other", sums, null) == null)
    check("sha bad digest", UpdateFiles.expectedSha("other", sums, "md5:abc") == null)

    // ---- the file for each system (v1.0.3's asset list + the Windows MSI the workflow builds)
    val names = listOf(
        "altstore.json", "SHA256SUMS", "Tubeless-1.0.3-chrome.zip", "Tubeless-1.0.3-ios.ipa",
        "Tubeless-1.0.3-linux-aarch64.AppImage", "Tubeless-1.0.3-linux-amd64.deb", "Tubeless-1.0.3-linux-arm64.deb",
        "Tubeless-1.0.3-linux-x86_64.AppImage", "Tubeless-mac-universal.dmg", "Tubeless-1.0.3-mac-universal.dmg",
        "Tubeless-1.0.3-win-x64.msi",
    )
    check("pick mac (versioned name first)", UpdateFiles.pick(names, Kind.MAC_APP, "aarch64") == "Tubeless-1.0.3-mac-universal.dmg")
    check("pick mac stable name only", UpdateFiles.pick(listOf("Tubeless-mac-universal.dmg"), Kind.MAC_APP, "x86_64") == "Tubeless-mac-universal.dmg")
    check("pick win", UpdateFiles.pick(names, Kind.WIN_MSI, "amd64") == "Tubeless-1.0.3-win-x64.msi")
    check("pick appimage x64", UpdateFiles.pick(names, Kind.APPIMAGE, "amd64") == "Tubeless-1.0.3-linux-x86_64.AppImage")
    check("pick appimage arm", UpdateFiles.pick(names, Kind.APPIMAGE, "aarch64") == "Tubeless-1.0.3-linux-aarch64.AppImage")
    check("pick deb x64", UpdateFiles.pick(names, Kind.DEB, "amd64") == "Tubeless-1.0.3-linux-amd64.deb")
    check("pick deb arm", UpdateFiles.pick(names, Kind.DEB, "aarch64") == "Tubeless-1.0.3-linux-arm64.deb")
    check("pick none", UpdateFiles.pick(names, Kind.NONE, "amd64") == null)
    check("pick win missing", UpdateFiles.pick(names.filterNot { it.endsWith(".msi") }, Kind.WIN_MSI, "amd64") == null)

    // ---- version order
    check("1.0.10 > 1.0.9", Remote.newer("1.0.10", "1.0.9"))
    check("1.1.0 > 1.0.99", Remote.newer("1.1.0", "1.0.99"))
    check("2.0 > 1.9.9", Remote.newer("2.0", "1.9.9"))
    check("1.0.3 !> 1.0.3", !Remote.newer("1.0.3", "1.0.3"))
    check("1.0.2 !> 1.0.3", !Remote.newer("1.0.2", "1.0.3"))

    // ---- the test feed, read by Remote as GitHub's JSON; a resumed download; a bad checksum
    val tmp = Files.createTempDirectory("tubeless-updatecheck").toFile()
    try {
        val feed = File(tmp, "feed").apply { mkdirs() }
        val payload = ByteArray(3_000_000) { (it * 31 % 251).toByte() }
        val app = File(feed, "Tubeless-9.9.9-linux-x86_64.AppImage").apply { writeBytes(payload) }
        val sha = AutoUpdate.sha256(app)
        File(feed, "SHA256SUMS").writeText("$sha  ${app.name}\n")
        Remote.feed = { AutoUpdate.feedJson(feed) }
        val r = runBlocking { Remote.newerReleaseWhere("v", "1.0.3", { it.endsWith("-linux-x86_64.AppImage") }) }
        check("feed release", r?.version == "9.9.9") { r.toString() }
        check("feed download", r?.download?.startsWith("file:") == true)
        check("feed assets", r?.assets?.map { it.name }?.toSet() == setOf(app.name, "SHA256SUMS")) { r?.assets.toString() }
        check("feed size", r?.assets?.first { it.name == app.name }?.size == payload.size.toLong())
        val none = runBlocking { Remote.newerReleaseWhere("v", "9.9.9", null) }
        check("feed not newer", none == null)
        Remote.feed = null

        val out = File(tmp, "dl/${app.name}")
        out.parentFile.mkdirs()
        // half a download left from before: Range is for http; a file: link copies whole, the .part is replaced
        File(out.path + ".part").writeBytes(payload.copyOf(1000))
        val got = AutoUpdate.download(app.toURI().toString(), payload.size.toLong(), out, sha)
        check("download", got.isFile && AutoUpdate.sha256(got) == sha && !File(out.path + ".part").exists())
        check("download again (already there)", AutoUpdate.download("file:/nonexistent", 0, out, sha) == out)
        val bad = runCatching { AutoUpdate.download(app.toURI().toString(), 0, File(tmp, "dl/bad"), "0".repeat(64), tries = 1) }
        check("download bad checksum refused", bad.isFailure && !File(tmp, "dl/bad").exists())

        // ---- the AppImage environment for the reopened app
        val e = mutableMapOf("APPDIR" to "/tmp/.mount_X", "APPIMAGE" to "/a/T.AppImage", "LD_LIBRARY_PATH" to "/tmp/.mount_X/usr/lib:/usr/local/lib",
            "PATH" to "/usr/bin:/tmp/.mount_X/usr/bin", "GTK_PATH" to "/tmp/.mount_X/usr/lib/gtk", "HOME" to "/home/runner")
        AutoUpdate.scrubAppImageEnv(e)
        check("env scrub", e == mapOf("LD_LIBRARY_PATH" to "/usr/local/lib", "PATH" to "/usr/bin", "HOME" to "/home/runner")) { e.toString() }

        // ---- the swap script (macOS / Linux) on throwaway folders, after a process that has ended
        if (!System.getProperty("os.name").startsWith("Windows")) {
            val apps = File(tmp, "Apps").apply { mkdirs() }
            val installed = File(apps, "Tubeless.app/Contents").apply { mkdirs() }.parentFile
            File(installed, "Contents/v").writeText("old")
            val staged = File(apps, ".tubeless-update/Tubeless.app/Contents").apply { mkdirs() }.parentFile
            File(staged, "Contents/v").writeText("new")
            val rec = File(tmp, "rec").apply { writeText("x") }
            val dead = ProcessBuilder("true").start().apply { waitFor() }.pid()
            val sh = File(tmp, "apply.sh")
            sh.writeText(AutoUpdate.SH_SCRIPT)
            val code = ProcessBuilder("/bin/sh", sh.path, dead.toString(), "MAC_APP", staged.path, installed.path, "0", rec.path).inheritIO().apply { environment()["TUBELESS_UPDATE_NO_VERIFY"] = "1" }.start().waitFor()
            check("swap exit", code == 0)
            check("swap new in place", File(installed, "Contents/v").readText() == "new")
            check("swap stage gone", !File(apps, ".tubeless-update").exists())
            check("swap record gone", !rec.exists())

            val img = File(tmp, "T.AppImage").apply { writeText("old"); setExecutable(true) }
            val imgNew = File(tmp, ".T.AppImage.update-9.9.9").apply { writeText("new"); setExecutable(true) }
            val rec2 = File(tmp, "rec2").apply { writeText("x") }
            ProcessBuilder("/bin/sh", sh.path, dead.toString(), "APPIMAGE", imgNew.path, img.path, "0", rec2.path).inheritIO().start().waitFor()
            check("appimage swap", img.readText() == "new" && img.canExecute() && !imgNew.exists() && !rec2.exists())
        }
    } finally {
        tmp.deleteRecursively()
    }

    println("updateCheck: $passed passed, $failed failed")
    exitProcess(if (failed == 0) 0 else 1)
}
