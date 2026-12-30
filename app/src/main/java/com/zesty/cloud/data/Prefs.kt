package com.zesty.cloud.data

import android.content.Context
import android.content.SharedPreferences

class Prefs(context: Context) {
    private val sp: SharedPreferences =
        context.getSharedPreferences("zesty_cloud", Context.MODE_PRIVATE)

    var apiBase: String
        get() = sp.getString("api_base", "https://api.zesty.cloud/v1") ?: "https://api.zesty.cloud/v1"
        set(v) = sp.edit().putString("api_base", v).apply()

    var token: String?
        get() = sp.getString("token", null)
        set(v) = sp.edit().putString("token", v).apply()

    var keepAlive: Boolean
        get() = sp.getBoolean("keep_alive", true)
        set(v) = sp.edit().putBoolean("keep_alive", v).apply()

    var autoFreeFire: Boolean
        get() = sp.getBoolean("auto_ff", true)
        set(v) = sp.edit().putBoolean("auto_ff", v).apply()

    var defaultCountry: String
        get() = sp.getString("default_country", "IN") ?: "IN"
        set(v) = sp.edit().putString("default_country", v).apply()

    var defaultAndroid: String
        get() = sp.getString("default_android", "13") ?: "13"
        set(v) = sp.edit().putString("default_android", v).apply()

    var defaultRoot: Boolean
        get() = sp.getBoolean("default_root", true)
        set(v) = sp.edit().putBoolean("default_root", v).apply()

    var unlimitedMode: Boolean
        get() = sp.getBoolean("unlimited", true)
        set(v) = sp.edit().putBoolean("unlimited", v).apply()
}
