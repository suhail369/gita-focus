package gita.pause.features.testscreen

/** The three apps Milestone 1 can pause. Brand names are the same in every language. */
enum class TestApp(val id: String, val label: String) {
    Instagram("com.instagram.android", "Instagram"),
    YouTube("com.google.android.youtube", "YouTube"),
    WhatsApp("com.whatsapp", "WhatsApp"),
    ;

    companion object {
        fun nameOf(id: String): String = entries.find { it.id == id }?.label ?: id
    }
}
