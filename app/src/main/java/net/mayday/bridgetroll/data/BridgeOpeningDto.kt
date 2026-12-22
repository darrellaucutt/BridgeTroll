package net.mayday.bridgetroll.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BridgeOpeningDto (
    @SerialName("entityname")
    val entityName: String? = null,

    @SerialName("opendatetime")
    val openDateTime: String? = null,

    @SerialName("closedatetime")
    val closeDateTime: String? = null,

    @SerialName("minutesopen")
    val minutesOpen: String? = null
)