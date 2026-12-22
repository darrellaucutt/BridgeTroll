package net.mayday.bridgetroll.data

data class BridgeDetails( val name: String,
                          val closedTime: Long,
                          val openTime: Long,
                          val minutesOpen: Int) {
}