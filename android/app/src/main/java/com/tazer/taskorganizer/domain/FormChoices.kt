package com.tazer.taskorganizer.domain

/** Pengulangan dropdown of the routine form (v2.0.1); bit (dayOfWeek - 1) per ISO day, as [RoutineSpec.daysMask]. */
enum class RepeatChoice(val label: String, val mask: Int?) {
    EVERY_DAY("Setiap Hari", RoutineSpec.EVERY_DAY),
    WEEKDAYS("Senin – Jumat", 0b001_1111),
    WEEKEND("Akhir Pekan", 0b110_0000),
    THRICE("3x Seminggu", 0b001_0101),
    CUSTOM("✎ Pilih Hari Kustom...", null);

    /** The seven day chips show only for a custom pick, or to adjust the days of 3x Seminggu. */
    val showsDays get() = this == CUSTOM || this == THRICE

    companion object {
        fun of(mask: Int) = entries.firstOrNull { it.mask == mask } ?: CUSTOM
    }
}

/** Dropdown + `Kustom...` values shared by the routine, task and settings forms (v2.0.1). */
object FormChoices {
    val DURATION_PRESETS = listOf(15, 30, 45, 60, 90, 120)
    /** Custom minutes accepted by the task estimate; routines use [RoutineSpec.DURATION_RANGE]. */
    val TASK_MINUTES_RANGE = 1..10080
    const val MAX_CATEGORY_LENGTH = 60

    /** Index of [value] in [presets], or -1 when it is a custom value (the dropdown then shows `Kustom`). */
    fun presetIndex(value: Int?, presets: List<Int>) = if (value == null) -1 else presets.indexOf(value)

    /** Digits typed in a `Kustom...` box, accepted only inside [range]. */
    fun parseMinutes(text: String, range: IntRange): Int? = text.trim().toIntOrNull()?.takeIf { it in range }

    /**
     * The category options: [suggested] plus [current] when an older task or routine uses a name that is no longer
     * suggested, so the dropdown always shows the stored value.
     */
    fun categoryOptions(suggested: List<String>, current: String): List<String> =
        (suggested + current).map(String::trim).filter(String::isNotEmpty).distinctBy { it.lowercase() }

    /**
     * The saved category list after `+ Kustom (isi sendiri)... → Pakai`, or null when [value] is blank, too long or
     * already saved (ignoring case), so nothing needs saving.
     */
    fun withCustomCategory(saved: List<String>, value: String): List<String>? {
        val clean = value.trim()
        if (clean.isEmpty() || clean.length > MAX_CATEGORY_LENGTH || saved.any { it.equals(clean, ignoreCase = true) }) return null
        return saved + clean
    }

    /** Repeat mask after toggling day chip [index] (0 = Senin). */
    fun toggleDay(mask: Int, index: Int) = mask xor (1 shl index)

    /** The repeat choice after toggling a day chip: still 3x Seminggu only while the mask matches it. */
    fun choiceAfterToggle(mask: Int) = if (RepeatChoice.of(mask) == RepeatChoice.THRICE) RepeatChoice.THRICE else RepeatChoice.CUSTOM
}
