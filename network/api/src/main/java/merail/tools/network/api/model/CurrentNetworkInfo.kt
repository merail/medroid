package merail.tools.network.api.model

data class CurrentNetworkInfo(
    val ipAddress: String,
    val gateway: String,
    val dnsServers: List<String>,
    val linkSpeedMbps: Int,
    val wifiBand: String?,
    val wifiChannel: Int?,
    val wifiSignalDbm: Int?,
) {
    val wifiSignalPercent: Int?
        get() = wifiSignalDbm?.let { rssi ->
            // Rough mapping of RSSI (dBm) to 0..100%, same scale used by Android Settings.
            when {
                rssi <= -100 -> 0
                rssi >= -50 -> 100
                else -> (rssi + 100) * 2
            }
        }
}
