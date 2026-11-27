package id.ac.ub.preluv.core.common

import java.text.NumberFormat
import java.util.Locale

private val IndonesiaLocale: Locale = Locale.Builder()
    .setLanguage("id")
    .setRegion("ID")
    .build()

/**
 * Formats integer IDR price into Indonesian grouping without decimal places, e.g. "Rp45.000".
 */
fun formatRupiah(amountIdr: Int): String {
    val formatter = NumberFormat.getIntegerInstance(IndonesiaLocale)
    return "Rp${formatter.format(amountIdr)}"
}
