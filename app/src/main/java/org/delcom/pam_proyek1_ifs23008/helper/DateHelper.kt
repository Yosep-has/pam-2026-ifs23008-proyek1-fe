package org.delcom.pam_proyek1_ifs23008.helper

import java.text.SimpleDateFormat

import java.util.Date

import java.util.Locale

import java.util.TimeZone

// Millis + jam/menit → tampilan dd/MM/yyyy HH:mm

fun millisToDisplayDate(millis: Long, hour: Int = 0, minute: Int = 0): String {

    val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    val date = sdf.format(Date(millis))

    return "$date ${hour.toString().padStart(2,'0')}:${minute.toString().padStart(2,'0')}"

}

// Millis + jam/menit → ISO string untuk BE

fun millisToIsoDate(millis: Long, hour: Int = 0, minute: Int = 0): String {

    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    sdf.timeZone = TimeZone.getTimeZone("UTC")

    val date = sdf.format(Date(millis))

    return "${date}T${hour.toString().padStart(2,'0')}:${minute.toString().padStart(2,'0')}:00Z"

}

// ISO string dari BE → millis untuk pre-fill kalender

fun isoDateToMillis(isoDate: String?): Long? {

    if (isoDate.isNullOrBlank()) return null

    return try {

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        sdf.timeZone = TimeZone.getTimeZone("UTC")

        sdf.parse(isoDate.substring(0, 10))?.time

    } catch (e: Exception) { null }

}

// Ambil jam dari ISO string

fun isoDateToHour(isoDate: String?): Int {

    if (isoDate.isNullOrBlank() || isoDate.length < 16) return 0

    return try { isoDate.substring(11, 13).toInt() } catch (e: Exception) { 0 }

}

// Ambil menit dari ISO string

fun isoDateToMinute(isoDate: String?): Int {

    if (isoDate.isNullOrBlank() || isoDate.length < 16) return 0

    return try { isoDate.substring(14, 16).toInt() } catch (e: Exception) { 0 }

}

// Tampilkan tanggal dari ISO string (untuk detail screen)

fun formatDisplayDate(isoDate: String?): String {

    if (isoDate.isNullOrBlank()) return "-"

    return try {

        val input = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        val output = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID"))

        val hour = isoDateToHour(isoDate)

        val minute = isoDateToMinute(isoDate)

        val date = input.parse(isoDate.substring(0, 10))

        val formatted = date?.let { output.format(it) } ?: isoDate

        "$formatted ${hour.toString().padStart(2,'0')}:${minute.toString().padStart(2,'0')}"

    } catch (e: Exception) { isoDate }

}