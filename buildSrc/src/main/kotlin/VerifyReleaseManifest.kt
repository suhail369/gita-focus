import javax.xml.parsers.DocumentBuilderFactory
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.w3c.dom.Element

/**
 * Fails the build when the finished release manifest holds a permission that the brief does not allow, or a part that
 * sends reports to Google. The speech library brings both, and an update may bring them back.
 */
@CacheableTask
abstract class VerifyReleaseManifest : DefaultTask() {

    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val mergedManifest: RegularFileProperty

    @get:Input
    abstract val applicationId: Property<String>

    // Gradle can only skip a task that leaves something behind, so the permissions are listed in a file.
    @get:OutputFile
    abstract val report: RegularFileProperty

    @TaskAction
    fun verify() {
        val found = permissionsInManifest()
        val forbidden = found - allowedPermissions()
        if (forbidden.isNotEmpty()) {
            throw GradleException(
                "The release manifest holds permissions that section 11 of docs/BRIEF.md does not allow:\n" +
                    forbidden.sorted().joinToString("\n") { "  $it" },
            )
        }
        val reporting = partsInManifest().filter { it.startsWith(GOOGLE_REPORTING) }
        if (reporting.isNotEmpty()) {
            throw GradleException(
                "The release manifest holds parts that send reports to Google. Remove them in app/src/main/AndroidManifest.xml:\n" +
                    reporting.sorted().joinToString("\n") { "  $it" },
            )
        }
        report.get().asFile.writeText(found.sorted().joinToString("\n", postfix = "\n"))
    }

    private fun allowedPermissions(): Set<String> = setOf(
        "android.permission.PACKAGE_USAGE_STATS",
        "android.permission.SYSTEM_ALERT_WINDOW",
        "android.permission.FOREGROUND_SERVICE",
        "android.permission.FOREGROUND_SERVICE_SPECIAL_USE",
        "android.permission.POST_NOTIFICATIONS",
        "android.permission.RECEIVE_BOOT_COMPLETED",
        "android.permission.RECORD_AUDIO",
        // AndroidX adds this one for the app's own use. It opens nothing outside the app.
        "${applicationId.get()}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
    )

    /** Covers `uses-permission`, its variants for certain Android versions, and permissions the app defines. */
    private fun permissionsInManifest(): Set<String> = elementsInManifest()
        .filter { it.tagName == "permission" || it.tagName.startsWith("uses-permission") }
        .map { it.getAttribute("android:name") }
        .toSet()

    /** Everything Android could start by name: services, receivers, providers and screens. */
    private fun partsInManifest(): Set<String> = elementsInManifest()
        .filter { it.tagName in setOf("service", "receiver", "provider", "activity") }
        .map { it.getAttribute("android:name") }
        .toSet()

    private fun elementsInManifest(): List<Element> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(mergedManifest.get().asFile)
        val elements = document.getElementsByTagName("*")
        return (0 until elements.length).map { elements.item(it) as Element }
    }

    private companion object {
        const val GOOGLE_REPORTING = "com.google.android.datatransport"
    }
}
