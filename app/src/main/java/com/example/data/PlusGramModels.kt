package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

data class ProxyItem(
    val id: String,
    val title: String,
    val server: String,
    val port: Int,
    val secret: String,
    val countryCode: String = "IR",
    val latencyMs: Int? = null,
    val isCustom: Boolean = false
) {
    fun toTgLink(): String {
        return "tg://proxy?server=$server&port=$port&secret=$secret"
    }
}

data class VaultItem(
    val id: String,
    val title: String,
    val content: String,
    val type: String = "Note", // "Note", "Username", "ChannelCode"
    val timestamp: Long = System.currentTimeMillis()
)

class PlusGramPreferences(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("plus_gram_prefs", Context.MODE_PRIVATE)
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()

    private val proxyListAdapterType = Types.newParameterizedType(List::class.java, ProxyItem::class.java)
    private val proxyAdapter = moshi.adapter<List<ProxyItem>>(proxyListAdapterType)

    private val vaultListAdapterType = Types.newParameterizedType(List::class.java, VaultItem::class.java)
    private val vaultAdapter = moshi.adapter<List<VaultItem>>(vaultListAdapterType)

    var selectedFont: String
        get() = prefs.getString("selected_font", "Vazirmatn") ?: "Vazirmatn"
        set(value) = prefs.edit().putString("selected_font", value).apply()

    var fontSizeMultiplier: Float
        get() = prefs.getFloat("font_size_multiplier", 1.0f)
        set(value) = prefs.edit().putFloat("font_size_multiplier", value).apply()

    var isPasscodeEnabled: Boolean
        get() = prefs.getBoolean("is_passcode_enabled", false)
        set(value) = prefs.edit().putBoolean("is_passcode_enabled", value).apply()

    var savedPasscode: String
        get() = prefs.getString("saved_passcode", "") ?: ""
        set(value) = prefs.edit().putString("saved_passcode", value).apply()

    var selectedUserAgentType: String
        get() = prefs.getString("user_agent_type", "Mobile") ?: "Mobile"
        set(value) = prefs.edit().putString("user_agent_type", value).apply()

    fun getCustomProxies(): List<ProxyItem> {
        val json = prefs.getString("custom_proxies_list", null) ?: return emptyList()
        return try {
            proxyAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveCustomProxies(list: List<ProxyItem>) {
        val json = proxyAdapter.toJson(list)
        prefs.edit().putString("custom_proxies_list", json).apply()
    }

    fun getVaultItems(): List<VaultItem> {
        val json = prefs.getString("vault_items_list", null) ?: return emptyList()
        return try {
            vaultAdapter.fromJson(json) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveVaultItems(list: List<VaultItem>) {
        val json = vaultAdapter.toJson(list)
        prefs.edit().putString("vault_items_list", json).apply()
    }
}
