package merail.tools.network.impl

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import merail.tools.core.ILogger
import merail.tools.network.api.INetworkDiagnostics
import merail.tools.network.api.model.CurrentNetworkInfo
import merail.tools.network.api.model.DnsRecord
import merail.tools.network.api.model.PingResult
import merail.tools.network.api.model.PortScanResult
import javax.inject.Inject

@HiltViewModel
internal class NetworkViewModel @Inject constructor(
    private val diagnostics: INetworkDiagnostics,
    private val logger: ILogger,
) : ViewModel() {

    private val _currentNetwork = MutableStateFlow<CurrentNetworkInfo?>(null)
    val currentNetwork: StateFlow<CurrentNetworkInfo?> = _currentNetwork.asStateFlow()

    private val _currentNetworkError = MutableStateFlow<String?>(null)
    val currentNetworkError: StateFlow<String?> = _currentNetworkError.asStateFlow()

    private val _pingResults = MutableStateFlow<List<PingResult>>(emptyList())
    val pingResults: StateFlow<List<PingResult>> = _pingResults.asStateFlow()

    private val _pingError = MutableStateFlow<String?>(null)
    val pingError: StateFlow<String?> = _pingError.asStateFlow()

    private val _pingRunning = MutableStateFlow(false)
    val pingRunning: StateFlow<Boolean> = _pingRunning.asStateFlow()

    private val _dnsRecords = MutableStateFlow<List<DnsRecord>>(emptyList())
    val dnsRecords: StateFlow<List<DnsRecord>> = _dnsRecords.asStateFlow()

    private val _dnsError = MutableStateFlow<String?>(null)
    val dnsError: StateFlow<String?> = _dnsError.asStateFlow()

    private val _portScanResults = MutableStateFlow<List<PortScanResult>>(emptyList())
    val portScanResults: StateFlow<List<PortScanResult>> = _portScanResults.asStateFlow()

    private val _portScanError = MutableStateFlow<String?>(null)
    val portScanError: StateFlow<String?> = _portScanError.asStateFlow()

    private val _portScanRunning = MutableStateFlow(false)
    val portScanRunning: StateFlow<Boolean> = _portScanRunning.asStateFlow()

    private val _whoisText = MutableStateFlow("")
    val whoisText: StateFlow<String> = _whoisText.asStateFlow()

    private val _whoisError = MutableStateFlow<String?>(null)
    val whoisError: StateFlow<String?> = _whoisError.asStateFlow()

    private val _whoisRunning = MutableStateFlow(false)
    val whoisRunning: StateFlow<Boolean> = _whoisRunning.asStateFlow()

    // Last-run query parameters, recorded so the AI-ready export can describe what was probed.
    internal var lastPingHost = ""
        private set
    internal var lastPingPort = 0
        private set
    internal var lastPingAttempts = 0
        private set
    internal var lastDnsHost = ""
        private set
    internal var lastPortScanHost = ""
        private set
    internal var lastPortScanStartPort = 0
        private set
    internal var lastPortScanEndPort = 0
        private set
    internal var lastWhoisDomain = ""
        private set

    init {
        refreshCurrentNetwork()
    }

    fun refreshCurrentNetwork() {
        viewModelScope.launch {
            _currentNetworkError.value = null
            try {
                _currentNetwork.value = diagnostics.getCurrentNetwork()
            } catch (e: Exception) {
                logger.error(TAG, "Failed to read current network", e)
                _currentNetworkError.value = e.message
            }
        }
    }

    fun ping(host: String, port: Int, attempts: Int, timeoutMs: Int) {
        lastPingHost = host
        lastPingPort = port
        lastPingAttempts = attempts
        viewModelScope.launch {
            _pingError.value = null
            _pingResults.value = emptyList()
            _pingRunning.value = true
            try {
                _pingResults.value = diagnostics.tcpPing(host, port, attempts, timeoutMs)
            } catch (e: Exception) {
                logger.error(TAG, "Ping failed for $host:$port", e)
                _pingError.value = e.message
            } finally {
                _pingRunning.value = false
            }
        }
    }

    fun dnsLookup(host: String) {
        lastDnsHost = host
        viewModelScope.launch {
            _dnsError.value = null
            _dnsRecords.value = emptyList()
            try {
                _dnsRecords.value = diagnostics.dnsLookup(host)
            } catch (e: Exception) {
                logger.error(TAG, "DNS lookup failed for $host", e)
                _dnsError.value = e.message
            }
        }
    }

    fun portScan(host: String, startPort: Int, endPort: Int, timeoutMs: Int) {
        lastPortScanHost = host
        lastPortScanStartPort = startPort
        lastPortScanEndPort = endPort
        viewModelScope.launch {
            _portScanError.value = null
            _portScanResults.value = emptyList()
            _portScanRunning.value = true
            try {
                _portScanResults.value = diagnostics.portScan(host, startPort, endPort, timeoutMs)
            } catch (e: Exception) {
                logger.error(TAG, "Port scan failed for $host", e)
                _portScanError.value = e.message
            } finally {
                _portScanRunning.value = false
            }
        }
    }

    fun whois(domain: String) {
        lastWhoisDomain = domain
        viewModelScope.launch {
            _whoisError.value = null
            _whoisText.value = ""
            _whoisRunning.value = true
            try {
                _whoisText.value = diagnostics.whois(domain)
            } catch (e: Exception) {
                logger.error(TAG, "Whois failed for $domain", e)
                _whoisError.value = e.message
            } finally {
                _whoisRunning.value = false
            }
        }
    }

    private companion object {
        const val TAG = "NetworkViewModel"
    }
}
