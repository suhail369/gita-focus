package gita.pause.domain

/** Redmi and POCO are Xiaomi's names, and iQOO is vivo's. Their phones may carry either name. */
private val brandsWithPopUpSwitch = setOf("xiaomi", "redmi", "poco", "vivo", "iqoo", "oppo", "realme")

/**
 * True on phones whose brand adds its own switch for screens opened from the background. Android has no way to
 * read that switch, so the app can only send the user there.
 */
fun hasPopUpSwitch(brand: String, maker: String): Boolean =
    brand.lowercase() in brandsWithPopUpSwitch || maker.lowercase() in brandsWithPopUpSwitch
