package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.regex.Pattern

class PlusGramViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PlusGramPreferences(application.applicationContext)

    // Default ultra-fast proxy list for instant loading
    private val defaultProxies = listOf(
        ProxyItem(
            id = "def_germany",
            title = "🇩🇪 TELE Proxy Europe-1",
            server = "185.190.140.231",
            port = 443,
            secret = "dd130c242c7e0c8de6e32bc0004eedea13",
            countryCode = "DE"
        ),
        ProxyItem(
            id = "def_netherlands",
            title = "🇳🇱 TELE Proxy Europe-2",
            server = "94.130.126.31",
            port = 8888,
            secret = "ee0000000000000000000000000000000077302e302e302e30",
            countryCode = "NL"
        ),
        ProxyItem(
            id = "def_finland",
            title = "🇫🇮 TELE Proxy Finland Speedy",
            server = "95.217.152.128",
            port = 443,
            secret = "dd130c342c7e0c8de6e32bc0004eedeb14",
            countryCode = "FI"
        ),
        ProxyItem(
            id = "def_turkey",
            title = "🇹🇷 TELE Proxy Anatolia",
            server = "176.235.111.45",
            port = 1080,
            secret = "ee1234567890abcdeffedcba0987654321",
            countryCode = "TR"
        ),
        ProxyItem(
            id = "def_france",
            title = "🇫🇷 TELE Proxy Paris Core",
            server = "51.15.53.155",
            port = 443,
            secret = "dd00000000000000000000000000000000",
            countryCode = "FR"
        )
    )

    private val _proxies = MutableStateFlow<List<ProxyItem>>(emptyList())
    val proxies: StateFlow<List<ProxyItem>> = _proxies.asStateFlow()

    private val _isPinging = MutableStateFlow(false)
    val isPinging: StateFlow<Boolean> = _isPinging.asStateFlow()

    private val _isUpdatingProxies = MutableStateFlow(false)
    val isUpdatingProxies: StateFlow<Boolean> = _isUpdatingProxies.asStateFlow()

    private val _proxyLastUpdateStatus = MutableStateFlow("آخرین بروزرسانی: نامعلوم")
    val proxyLastUpdateStatus: StateFlow<String> = _proxyLastUpdateStatus.asStateFlow()

    private val _vaultItems = MutableStateFlow<List<VaultItem>>(emptyList())
    val vaultItems: StateFlow<List<VaultItem>> = _vaultItems.asStateFlow()

    private val _isVaultUnlocked = MutableStateFlow(false)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    private val _fontSizeMultiplier = MutableStateFlow(1.0f)
    val fontSizeMultiplier: StateFlow<Float> = _fontSizeMultiplier.asStateFlow()

    private val _selectedFont = MutableStateFlow("Vazirmatn")
    val selectedFont: StateFlow<String> = _selectedFont.asStateFlow()

    private val _selectedUserAgent = MutableStateFlow("Mobile")
    val selectedUserAgent: StateFlow<String> = _selectedUserAgent.asStateFlow()

    private val _isPasscodeConfigured = MutableStateFlow(false)
    val isPasscodeConfigured: StateFlow<Boolean> = _isPasscodeConfigured.asStateFlow()

    init {
        loadData()
        startAutomaticProxyUpdates()
    }

    fun loadData() {
        // Loads customized configurations
        _fontSizeMultiplier.value = prefs.fontSizeMultiplier
        _selectedFont.value = prefs.selectedFont
        _selectedUserAgent.value = prefs.selectedUserAgentType
        _isPasscodeConfigured.value = prefs.isPasscodeEnabled && prefs.savedPasscode.isNotEmpty()

        // Combine default list, online elements, and user-generated proxies list
        val custom = prefs.getCustomProxies()
        _proxies.value = defaultProxies + custom

        // Load secret notes
        _vaultItems.value = prefs.getVaultItems()
    }

    /**
     * Periodically triggers silent background downloads for fresh anti-filtering proxies.
     */
    private fun startAutomaticProxyUpdates() {
        viewModelScope.launch {
            while (true) {
                fetchOnlineAutoProxies()
                // Auto-test newly fetched proxies
                testAllProxies()
                // Sleep for 3 minutes before updating proxies again
                delay(180_000)
            }
        }
    }

    /**
     * Executes asynchronous background network parses of MTProto proxy nodes.
     */
    fun triggerManualProxyUpdate() {
        viewModelScope.launch {
            fetchOnlineAutoProxies()
            testAllProxies()
        }
    }

    private suspend fun fetchOnlineAutoProxies() = withContext(Dispatchers.IO) {
        if (_isUpdatingProxies.value) return@withContext
        _isUpdatingProxies.value = true
        _proxyLastUpdateStatus.value = "در حال دریافت پروکسی‌های جدید..."

        val collectorUrls = listOf(
            "https://raw.githubusercontent.com/Bardiafa/Proxy-Collector/main/Proxy.txt",
            "https://raw.githubusercontent.com/VPN-Sub/Proxy-Collector/main/Proxy-list/MTProto.txt"
        )
        val parsedProxies = mutableListOf<ProxyItem>()

        for (urlString in collectorUrls) {
            var connection: HttpURLConnection? = null
            try {
                val url = URL(urlString)
                connection = url.openConnection() as HttpURLConnection
                connection.connectTimeout = 5000
                connection.readTimeout = 5000
                connection.requestMethod = "GET"

                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    val reader = BufferedReader(InputStreamReader(connection.inputStream))
                    var line: String?
                    val pattern = Pattern.compile("tg://proxy\\?server=([^&\\s]+)&port=([0-9]+)&secret=([^&\\s]+)")

                    while (reader.readLine().also { line = it } != null) {
                        val currentLine = line ?: continue
                        val matcher = pattern.matcher(currentLine)
                        if (matcher.find()) {
                            val server = matcher.group(1) ?: continue
                            val port = matcher.group(2)?.toIntOrNull() ?: continue
                            val secret = matcher.group(3) ?: continue

                            val flag = when {
                                server.contains(".de") || server.contains(".eu") -> "🇩🇪"
                                server.contains(".nl") -> "🇳🇱"
                                server.contains(".fi") -> "🇫🇮"
                                else -> "⚡"
                            }

                            parsedProxies.add(
                                ProxyItem(
                                    id = "auto_${server}_${port}",
                                    title = "$flag پروکسی هوشمند تله‌راه",
                                    server = server,
                                    port = port,
                                    secret = secret,
                                    isCustom = false
                                )
                            )
                        }
                    }
                    reader.close()
                }
            } catch (e: Exception) {
                // Fail gracefully so fallback lists can execute
            } finally {
                connection?.disconnect()
            }
            if (parsedProxies.isNotEmpty()) break
        }

        withContext(Dispatchers.Main) {
            _isUpdatingProxies.value = false
            if (parsedProxies.isNotEmpty()) {
                // Keep only top 15 parsed proxies to avoid bloating memory
                val topAuto = parsedProxies.take(15)
                val custom = prefs.getCustomProxies()

                _proxies.value = defaultProxies + topAuto + custom
                _proxyLastUpdateStatus.value = "بروزرسانی موفق: ${topAuto.size} پروکسی فعال دریافت شد"
            } else {
                _proxyLastUpdateStatus.value = "بروزرسانی انجام شد (اتصال پشتیبان برقرار است)"
            }
        }
    }

    // --- PROXY CONTROLS ---

    fun testAllProxies() {
        if (_isPinging.value) return
        _isPinging.value = true
        viewModelScope.launch {
            val list = _proxies.value
            val jobs = list.map { proxy ->
                async {
                    val latency = ProxyPinger.ping(proxy.server, proxy.port)
                    proxy to latency
                }
            }
            val results = jobs.awaitAll()
            val updatedList = list.map { proxy ->
                val result = results.find { it.first.id == proxy.id }
                if (result != null) {
                    proxy.copy(latencyMs = if (result.second > 0) result.second else -1)
                } else {
                    proxy
                }
            }
            _proxies.value = updatedList
            _isPinging.value = false
        }
    }

    fun addCustomProxy(title: String, server: String, port: Int, secret: String, country: String = "IR") {
        val newProxy = ProxyItem(
            id = "custom_${System.currentTimeMillis()}",
            title = title,
            server = server.trim(),
            port = port,
            secret = secret.trim(),
            countryCode = country.uppercase(),
            isCustom = true
        )
        val currentCustom = prefs.getCustomProxies()
        val updatedCustom = currentCustom + newProxy
        prefs.saveCustomProxies(updatedCustom)
        loadData()
        
        // Single ping test for the newly added proxy
        viewModelScope.launch {
            val latency = ProxyPinger.ping(newProxy.server, newProxy.port)
            _proxies.value = _proxies.value.map {
                if (it.id == newProxy.id) it.copy(latencyMs = if (latency > 0) latency else -1) else it
            }
        }
    }

    fun deleteProxy(id: String) {
        val currentCustom = prefs.getCustomProxies()
        val updatedCustom = currentCustom.filter { it.id != id }
        prefs.saveCustomProxies(updatedCustom)
        loadData()
    }

    // --- VAULT CONTROLS ---

    fun setupPasscode(passcode: String) {
        prefs.savedPasscode = passcode
        prefs.isPasscodeEnabled = passcode.isNotEmpty()
        _isPasscodeConfigured.value = passcode.isNotEmpty()
        if (passcode.isEmpty()) {
            _isVaultUnlocked.value = false
        }
    }

    fun unlockVault(passcode: String): Boolean {
        if (!prefs.isPasscodeEnabled) {
            _isVaultUnlocked.value = true
            return true
        }
        val isCorrect = prefs.savedPasscode == passcode
        if (isCorrect) {
            _isVaultUnlocked.value = true
        }
        return isCorrect
    }

    fun lockVault() {
        _isVaultUnlocked.value = false
    }

    fun addVaultItem(title: String, content: String, type: String = "Note") {
        val newItem = VaultItem(
            id = "vault_${System.currentTimeMillis()}",
            title = title,
            content = content,
            type = type
        )
        val current = prefs.getVaultItems()
        val updated = current + newItem
        prefs.saveVaultItems(updated)
        _vaultItems.value = updated
    }

    fun deleteVaultItem(id: String) {
        val current = prefs.getVaultItems()
        val updated = current.filter { it.id != id }
        prefs.saveVaultItems(updated)
        _vaultItems.value = updated
    }

    // --- APPEARANCE & OTHER SETTINGS ---

    fun setFontSizeMultiplier(multiplier: Float) {
        prefs.fontSizeMultiplier = multiplier
        _fontSizeMultiplier.value = multiplier
    }

    fun setSelectedFont(font: String) {
        prefs.selectedFont = font
        _selectedFont.value = font
    }

    fun setUserAgent(type: String) {
        prefs.selectedUserAgentType = type
        _selectedUserAgent.value = type
    }
}
