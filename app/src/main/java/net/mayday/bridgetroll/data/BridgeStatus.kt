package net.mayday.bridgetroll.data

data class BridgeStatus(
    val name: String,
    val lastOpenedForBoats: String,
    val lastClosForBoats: String?,
    val timeOpened: Int,
    val state: BridgeState,
    val source: DataSourceOrigin = DataSourceOrigin.HISTORICAL
)
