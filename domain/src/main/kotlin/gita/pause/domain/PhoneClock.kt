package gita.pause.domain

interface PhoneClock {

    /** The time on the wall. The user can change it, and Android stamps screen changes with it. */
    fun wallMillis(): Long

    /** Time since the phone started. Nobody can change it, so passes count in it. */
    fun sinceStartMillis(): Long
}
