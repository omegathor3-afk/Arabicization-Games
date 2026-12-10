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
 * The device half of A10, on a fixture: `fixtures/binding-button` is not a game. It does what a game's UI layer does
 * with an input binding, and nothing else, so this test can say one thing without hedging: the Arabic build of a
 * fixture, produced by our own pipeline, shows the translated label on a device, keeps the `[interact]` binding in the
 * resource so the fixture's swap finds it, and the press fires the action.
 *
 * The APK comes from the real pipeline: [AndroidResourceLocalizer.transformEnglishStringsToUnsigned] over the fixture
 * APK, signed here, and installed through a PackageInstaller session. A hand-made APK with a swapped label would prove
 * the swap contract and nothing about ARABIFY, which is why this path exists at all.
 *
 * The fixture APK is staged into the test APK's own assets by the workflow, so the test needs no device storage
 * permission: /sdcard is not readable by the instrumentation process on API 35, and a push there failed with EACCES.
 */
@RunWith(AndroidJUnit4::class)
class BindingFixtureDeviceInstrumentedTest {

    private val fixturePackage = "com.omega.fixture.binding"
    private val fixtureActivity = "$fixturePackage/com.omega.fixture.binding.BindingActivity"

    /** The fixture's string table is four player-facing lines; a fixed map keeps the test about the pipeline. */
    private val fixtureTranslations = mapOf(
        "Binding fixture" to "fixture الربط",
        "Open the door" to "افتح الباب",
        "Nothing pressed yet." to "لم يُضغط شيء بعد.",
        "The interact action fired." to "تم تفعيل أمر التفاعل.",
    )

    /**
     * The lane hands the translator the *protected* text: `[interact] Open the door` arrives with the binding already
     * swapped for a marker, so a lookup on the whole string never matches. Translate the prose inside it and leave the
     * marker alone, which is what a real translator of a tokenised string does.
     */
    private fun translate(source: String): String {
        val prose = source.trim()
        val match = fixtureTranslations.entries.firstOrNull { prose.contains(it.key) } ?: return prose
        return prose.replace(match.key, match.value)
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
            // setAppPackageName is a void Android API; do not chain it as a builder.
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
        // The instrumentation process cannot reliably read /sdcard directly on API 35
        // (scoped storage). The shell identity that runs uiautomator can read the dump,
        // so stream it back through executeShellCommand instead of using java.io.File.
        val path = "/sdcard/arabify-fixture-dump.xml"
        val result = runShell("uiautomator dump $path")
        if (!result.contains("dumped to", ignoreCase = true)) return ""
        return runShell("cat $path").also {
            runCatching { runShell("rm -f $path") }
        }.takeIf { it.contains("<hierarchy") }.orEmpty()
    }

    private fun waitForText(expected: String, timeoutMs: Long = 15_000): String {
        val deadline = System.currentTimeMillis() + timeoutMs
        var last = ""
        while (System.currentTimeMillis() < deadline) {
            last = dumpHierarchy()
            if (last.contains(expected)) return last
            Thread.sleep(500)
        }
        return last
    }

    /** Return the complete uiautomator node element; hierarchy order/indentation is not significant. */
    private fun nodeElement(dump: String, matches: (String) -> Boolean): String? =
        Regex("<node\\b[^>]*>").findAll(dump).map { it.value }.firstOrNull(matches)

    /** The text of one node by resource id, read straight off the hierarchy instead of guessed. */
    private fun nodeText(dump: String, id: String): String? =
        nodeElement(dump) { it.contains("$fixturePackage:id/$id") }
            ?.let { Regex("text=\"([^\"]*)\"").find(it)?.groupValues?.get(1) }

    private fun nodeCentre(dump: String, id: String): Pair<Int, Int>? {
        val resourceId = "$fixturePackage:id/$id"
        val node = nodeElement(dump) { it.contains(resourceId) } ?: return null
        val bounds = Regex("bounds=\"\\[(\\d+),(\\d+)\\]\\[(\\d+),(\\d+)\\]\"").find(node) ?: return null
        val (x1, y1, x2, y2) = bounds.destructured
        return (x1.toInt() + x2.toInt()) / 2 to (y1.toInt() + y2.toInt()) / 2
    }

    /** Waits until the hierarchy shows a node with this id, so the record never reads a half-drawn screen. */
    private fun waitForNode(id: String, timeoutMs: Long = 15_000): String {
        val deadline = System.currentTimeMillis() + timeoutMs
        var last = ""
        while (System.currentTimeMillis() < deadline) {
            last = dumpHierarchy()
            if (last.contains("$fixturePackage:id/$id")) return last
            Thread.sleep(500)
        }
        return last
    }

    private fun centreOf(dump: String, text: String): Pair<Int, Int>? {
        val node = dump.split("<node ").firstOrNull { it.contains("text=\"$text\"") } ?: return null
        val bounds = Regex("bounds=\"\\[(\\d+),(\\d+)\\]\\[(\\d+),(\\d+)\\]\"").find(node) ?: return null
        val (x1, y1, x2, y2) = bounds.destructured
        return (x1.toInt() + x2.toInt()) / 2 to (y1.toInt() + y2.toInt()) / 2
    }

    @Test
    fun theArabicFixtureBuildShowsTheTranslatedLabelAndFiresTheAction() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val work = File(instrumentation.targetContext.cacheDir, "binding-fixture")
        work.mkdirs()
        // The fixture APK travels inside the test APK, so this needs no storage permission on the device.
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
        // Record mode exists because three attempts in a row failed on a number written from reading the code rather
        // than from the lane: the expected values are read off the device here and pinned afterwards. It is a
        // measurement, not a pass: it prints one line and asserts nothing, and the workflow only turns it on while
        // .github/binding-fixture-record.txt exists.
        val record = InstrumentationRegistry.getArguments().getString("record") == "true"
        if (!record) {
            // Five resources handled, none refused: the fifth is the bare `[interact]`, which carries no prose and
            // travels through with the token intact. The screen assertions below are what prove the token survived.
            assertEquals("the pipeline's handled set changed: ${report.skipReasons}", 5, report.translatedStrings)
            assertEquals("a fixture string was refused: ${report.skipReasons}", emptyMap<String, Int>(), report.skipReasons)
        }
        ApkSigningService.signAndVerify(context, unsigned, arabic)

        // Install through PackageInstaller rather than passing an app-scoped file path to
        // the shell CLI. Android 11+ scoped-storage rules can make that path unreadable to
        // the package installer even though the instrumentation process can read it.
        installFixtureWithPackageInstaller(context, arabic)
        runShell("am start -W -n $fixtureActivity")

        if (record) {
            val first = waitForNode("binding_button")
            val label = nodeText(first, "binding_button").orEmpty()
            val centre = nodeCentre(first, "binding_button") ?: error("no button bounds in the hierarchy")
            runShell("input tap ${centre.first} ${centre.second}")
            val after = waitForNode("binding_result")
            println(
                "FIXTURE-RECORD translated=${report.translatedStrings} skipped=${report.skippedStrings} " +
                    "reasons=${report.skipReasons.toSortedMap()} discovered=${report.discoveredStrings} " +
                    "label=[$label] afterTap=[${nodeText(after, "binding_result").orEmpty()}] " +
                    "rawTokenOnScreen=${first.contains("[interact]")}",
            )
            runShell("pm uninstall $fixturePackage")
            return
        }

        // The label the player reads: Arabic, and the binding is gone from the visible text because the fixture's own
        // swap replaced it with the icon. If the pipeline had dropped the token, the fixture would show it raw.
        val shown = waitForText("افتح الباب")
        assertTrue("the Arabic label never appeared on screen: $shown", shown.contains("افتح الباب"))
        assertTrue("the raw binding reached the player: $shown", !shown.contains("[interact]"))
        assertTrue("the idle line is missing, so the activity may not be the fixture", shown.contains("لم يُضغط شيء بعد."))

        val centre = centreOf(shown, "\uD83D\uDC46 افتح الباب")
            ?: centreOf(shown, "افتح الباب")
            ?: error("could not find the button bounds in the hierarchy")
        runShell("input tap ${centre.first} ${centre.second}")

        val afterPress = waitForText("تم تفعيل أمر التفاعل.")
        assertTrue(
            "the press did not fire the interact action; the fixture's swap found no binding: $afterPress",
            afterPress.contains("تم تفعيل أمر التفاعل."),
        )
        runShell("pm uninstall $fixturePackage")
    }

    private companion object {
        /** Where the workflow stages the fixture APK inside the test APK. A fixture, never a game. */
        const val FIXTURE_ASSET = "binding-fixture/binding-button-debug.apk"
    }
}
