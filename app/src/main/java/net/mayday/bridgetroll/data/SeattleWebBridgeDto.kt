package net.mayday.bridgetroll.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SeattleWebBridgeDto(
    @SerialName("BridgeID")
    val bridgeId: Int? = null,

    @SerialName("DisplayName")
    val displayName: String? = null,

    @SerialName("Latitude")
    val latitude: Double? = null,

    @SerialName("Longitude")
    val longitude: Double? = null,

    @SerialName("Name")
    val name: String? = null,

    @SerialName("Status")
    val status: String? = null,
)
