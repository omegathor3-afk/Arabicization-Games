package com.omega.arabify

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageInstaller
import android.os.ParcelFileDescriptor
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Device proof for A10 on the binding-button fixture (not a game).
 * The APK is localized through the production Android resource pipeline, signed, installed with PackageInstaller,
 * then inspected and tapped through the Android UI hierarchy.
 */
@RunWith(AndroidJUnit4::class)
class BindingFixtureDeviceInstrumentedTest {

    private val fixturePackage = "com.omega.fixture.binding"
    private val fixtureActivity = "$fixturePackage/com.omega.fixture.binding.BindingActivity"

    private val fixtureTranslations = mapOf(
        "Binding fixture" to "fixture الربط",
        "OPEN THE DOOR" to "افتح الباب",
        "Nothing pressed yet." to "لم يُضغط شيء بعد.",
        "The interact action fired." to "تم تفعيل أمر التفاعل.",
    )

    private fun translate(source: String): String {
        val prose = source.trim()
        // Resource text can be title-cased or uppercased by a game's build pipeline.
        // Match the known phrase without case sensitivity, but preserve the source prefix
        // (for example the [interact] binding) and all surrounding text byte-for-byte.
        val match = fixtureTranslations.entries.firstNotNullOfOrNull { entry ->
            val start = prose.indexOf(entry.key, ignoreCase = true)
            if (start < 0) null else Triple(start, entry.key, entry.value)
        } ?: return prose
        return prose.replaceRange(match.first, match.first + match.second.length, match.third)
    }

    private fun runShell(command: String): String {
        val descriptor = InstrumentationRegistry.getInstrumentation().uiAutomation.executeShellCommand("$command 2>&1")
        return ParcelFileDescriptor.AutoCloseInputStream(descriptor).use { String(it.readBytes()) }
    }

    private fun installFixtureWithPackageInstaller(context: Context, apk: File) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val installer = context.packageManager.packageInstaller
        val action = "${context.packageName}.BINDING_FIXTURE_INSTALL_RESULT"
        val completed = CountDownLatch(1)
        val installStatus = AtomicInteger(PackageInstaller.STATUS_FAILURE)
        val statusMessage = AtomicReference("installer did not return a status")
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(receiverContext: Context, intent: Intent) {
                installStatus.set(intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE))
                statusMessage.set(intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE).orEmpty())
                completed.countDown()
            }
        }
        var sessionId = -1
        var receiverRegistered = false
        instrumentation.uiAutomation.adoptShellPermissionIdentity("android.permission.INSTALL_PACKAGES")
        try {
            val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
            params.setAppPackageName(fixturePackage)
            sessionId = installer.createSession(params)
            context.registerReceiver(receiver, IntentFilter(action), Context.RECEIVER_NOT_EXPORTED)
            receiverRegistered = true
            val callback = PendingIntent.getBroadcast(
                context,
                sessionId,
                Intent(action).setPackage(context.packageName),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE,
            )
            installer.openSession(sessionId).use { session ->
                apk.inputStream().use { input ->
                    session.openWrite("base.apk", 0, apk.length()).use { output ->
                        input.copyTo(output)
                        session.fsync(output)
                    }
                }
                session.commit(callback.intentSender)
            }
            assertTrue("PackageInstaller did not finish within 60 seconds", completed.await(60, TimeUnit.SECONDS))
            assertEquals("PackageInstaller failed: ${statusMessage.get()}", PackageInstaller.STATUS_SUCCESS, installStatus.get())
        } finally {
            instrumentation.uiAutomation.dropShellPermissionIdentity()
            if (receiverRegistered) runCatching { context.unregisterReceiver(receiver) }
            if (sessionId >= 0 && installStatus.get() != PackageInstaller.STATUS_SUCCESS) {
                runCatching { installer.abandonSession(sessionId) }
            }
        }
    }

    private fun dumpHierarchy(): String {
        // Read the active accessibility tree directly. Shell-based uiautomator dumps
        // can return an empty document on headless API-35 emulators even while the
        // activity is visible; querying UiAutomation avoids filesystem and shell races.
        val root = InstrumentationRegistry.getInstrumentation().uiAutomation.rootInActiveWindow
            ?: return ""
        val output = StringBuilder("<hierarchy>")
        fun appendNode(node: android.view.accessibility.AccessibilityNodeInfo) {
            val bounds = android.graphics.Rect().also(node::getBoundsInScreen)
            fun escaped(value: CharSequence?): String =
                value?.toString()
                    ?.replace("&", "&amp;")
                    ?.replace("\"", "&quot;")
                    ?.replace("<", "&lt;")
                    ?.replace(">", "&gt;")
                    .orEmpty()
            output.append("<node text=").append('"').append(escaped(node.text))
                .append('"').append(" content-desc=").append('"').append(escaped(node.contentDescription))
                .append('"').append(" resource-id=").append('"').append(escaped(node.viewIdResourceName))
                .append('"').append(" bounds=").append('"').append('[')
                .append(bounds.left).append(',').append(bounds.top).append("][")
                .append(bounds.right).append(',').append(bounds.bottom).append(']').append('"').append('>')
            for (index in 0 until node.childCount) {
                node.getChild(index)?.let(::appendNode)
            }
            output.append("</node>")
        }
        appendNode(root)
        output.append("</hierarchy>")
        return output.toString()
    }

    /**
     * A headless API-35 emulator can stall Pixel Launcher while PackageManager
     * indexes the freshly installed fixture. Android surfaces this as a system
     * ANR dialog over the fixture. Tap only the explicit system "Wait" action
     * for that exact launcher dialog; never dismiss an app crash or an unknown
     * dialog, and keep waiting for the fixture's own accessible content.
     */
    private fun recoverPixelLauncherAnr(dump: String): Boolean {
        if (!dump.contains("Pixel Launcher isn't responding") &&
            !dump.contains("Pixel Launcher is not responding")
        ) return false

        val waitButton = nodeElement(dump) {
            it.contains("resource-id=\\\"android:id/aerr_wait\\\"")
        } ?: return false
        val centre = boundsCentre(waitButton) ?: return false
        runShell("input tap ${centre.first} ${centre.second}")
        return true
    }

    private fun waitForText(expected: String, timeoutMs: Long = 15_000): String {
        val deadline = System.currentTimeMillis() + timeoutMs
        var last = ""
        while (System.currentTimeMillis() < deadline) {
            last = dumpHierarchy()
            if (last.contains(expected)) return last
            if (recoverPixelLauncherAnr(last)) {
                Thread.sleep(1_000)
                continue
            }
            Thread.sleep(500)
        }
        return last
    }

    private fun nodeElement(dump: String, matches: (String) -> Boolean): String? =
        Regex("<node\\b[^>]*>").findAll(dump).map { it.value }.firstOrNull(matches)

    private fun nodeText(dump: String, id: String): String? =
        nodeElement(dump) { it.contains("$fixturePackage:id/$id") }
            ?.let { Regex("text=\\\"([^\\\"]*)\\\"").find(it)?.groupValues?.get(1) }

    private fun nodeCentre(dump: String, id: String): Pair<Int, Int>? {
        val resourceId = "$fixturePackage:id/$id"
        val node = nodeElement(dump) { it.contains(resourceId) } ?: return null
        return boundsCentre(node)
    }

    private fun boundsCentre(node: String): Pair<Int, Int>? {
        val bounds = Regex("bounds=\\\"\\[(\\d+),(\\d+)\\]\\[(\\d+),(\\d+)\\]\\\"").find(node)
            ?: return null
        val (x1, y1, x2, y2) = bounds.destructured
        return (x1.toInt() + x2.toInt()) / 2 to (y1.toInt() + y2.toInt()) / 2
    }

    private fun centreOf(dump: String, text: String): Pair<Int, Int>? {
        val node = Regex("<node\\b[^>]*>").findAll(dump).map { it.value }
            .firstOrNull { it.contains("text=\\\"$text\\\"") } ?: return null
        return boundsCentre(node)
    }

    @Test
    fun theArabicFixtureBuildShowsTheTranslatedLabelAndFiresTheAction() {
        assertEquals("title-case fixture labels must translate while preserving the binding", "[interact] افتح الباب", translate("[interact] Open the door"))
        assertEquals("uppercase fixture labels must translate while preserving the leading icon", "👆 افتح الباب", translate("👆 OPEN THE DOOR"))
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val work = File(instrumentation.targetContext.cacheDir, "binding-fixture")
        work.mkdirs()
        val fixtureApk = File(work, "binding-button-debug.apk")
        instrumentation.context.assets.open(FIXTURE_ASSET).use { input ->
            fixtureApk.outputStream().use { output -> input.copyTo(output) }
        }
        assertTrue("fixture APK was not staged into the test APK: $FIXTURE_ASSET", fixtureApk.length() > 0L)
        val unsigned = File(work, "binding-button-unsigned.apk")
        val arabic = File(work, "binding-button-ar.apk")
        val context = instrumentation.targetContext

        val report = runBlocking {
            AndroidResourceLocalizer.transformEnglishStringsToUnsigned(
                inputApk = fixtureApk,
                unsignedApk = unsigned,
                translate = { source -> translate(source) },
            )
        }
        val record = InstrumentationRegistry.getArguments().getString("record") == "true"
        if (!record) {
            assertEquals("the pipeline's handled set changed: ${report.skipReasons}", 5, report.translatedStrings)
            assertEquals("a fixture string was refused: ${report.skipReasons}", emptyMap<String, Int>(), report.skipReasons)
        }
        ApkSigningService.signAndVerify(context, unsigned, arabic)
        installFixtureWithPackageInstaller(context, arabic)
        // Resolve the launchable component from the *installed, rebuilt* APK.
        // Resource/manifest rebuilds may normalize the activity class name; using
        // the source manifest's guessed component can return to the home screen.
        // Always remove the installed fixture, including when launch, hierarchy, or tap assertions fail.
        // A failed assertion must not poison the next CI retry with an already-installed package.
        try {
            val resolved = runShell(
                "cmd package resolve-activity --brief -a android.intent.action.MAIN " +
                    "-c android.intent.category.LAUNCHER $fixturePackage"
            ).lineSequence().map(String::trim)
                .lastOrNull { it.contains('/') && !it.startsWith("No activity", ignoreCase = true) }
            assertTrue("the installed fixture has no resolvable launcher activity: $resolved", !resolved.isNullOrBlank())

            runShell("am force-stop $fixturePackage")
            val launchResult = runShell("am start -W -n $resolved")
            assertTrue(
                "the installed fixture did not launch its resolved activity: $launchResult",
                launchResult.contains("Status: ok") && launchResult.contains("Activity:"),
            )
            instrumentation.waitForIdleSync()
            val resumed = runShell("dumpsys activity activities")
            assertTrue(
                "the fixture activity is not the resumed foreground activity: $resumed",
                resumed.contains(fixturePackage),
            )

            val shown = waitForText("افتح الباب")
            assertTrue("the Arabic label never appeared on screen: $shown", shown.contains("افتح الباب"))
            assertTrue("the raw binding reached the player: $shown", !shown.contains("[interact]"))
            assertTrue("the idle line is missing, so the activity may not be the fixture", shown.contains("لم يُضغط شيء بعد."))

            // Resource IDs are not guaranteed to be exposed by every OEM/emulator hierarchy. Prefer them,
            // but fall back to the visible translated label; both paths tap the actual rendered control.
            val centre = nodeCentre(shown, "binding_button")
                ?: centreOf(shown, "👆 افتح الباب")
                ?: centreOf(shown, "افتح الباب")
                ?: error("could not find the translated button bounds in the UI hierarchy: $shown")
            val observedLabel = nodeText(shown, "binding_button").orEmpty().ifBlank { "افتح الباب" }
            runShell("input tap ${centre.first} ${centre.second}")

            val afterPress = waitForText("تم تفعيل أمر التفاعل.")
            if (!record) {
                assertTrue(
                    "the press did not fire the interact action; the fixture's swap found no binding: $afterPress",
                    afterPress.contains("تم تفعيل أمر التفاعل."),
                )
            } else {
                println(
                    "FIXTURE-RECORD translated=${report.translatedStrings} skipped=${report.skippedStrings} " +
                        "reasons=${report.skipReasons.toSortedMap()} discovered=${report.discoveredStrings} " +
                        "label=[$observedLabel] afterTap=[${nodeText(afterPress, "binding_result").orEmpty()}] " +
                        "rawTokenOnScreen=${shown.contains("[interact]")}",
                )
            }
            } finally {
            // Cleanup is best-effort so it never masks the original test failure.
            runCatching { runShell("pm uninstall $fixturePackage") }
        }
    }

    private companion object {
        const val FIXTURE_ASSET = "binding-fixture/binding-button-debug.apk"
    }
}