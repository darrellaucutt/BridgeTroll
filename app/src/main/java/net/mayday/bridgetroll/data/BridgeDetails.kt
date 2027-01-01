package net.mayday.bridgetroll.data

import android.os.Build
import androidx.annotation.RequiresApi
import net.mayday.bridgetroll.data.BridgeViewModel.Companion.pattern
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class BridgeDetails(
    val name: String,
    val closedTime: Long,
    val openTime: Long,
    val minutesOpen: Int,
    val source: DataSourceOrigin = DataSourceOrigin.HISTORICAL
) {

    @RequiresApi(Build.VERSION_CODES.O)
    override fun toString(): String {
        return "Bridge $name [$source]. open for boats: ${longToDate(openTime)} closed for boats: ${
            longToDate(
                closedTime
            )
        } minutes open $minutesOpen"
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun longToDate(time: Long): String {
        val instant = Instant.ofEpochMilli(time)
        val formatter = DateTimeFormatter.ofPattern(pattern, Locale.getDefault())

        return instant.atZone(ZoneId.systemDefault()).format(formatter)
    }
}
