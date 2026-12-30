package com.zesty.cloud.data

import com.google.gson.annotations.SerializedName

data class CloudDevice(
    val id: String,
    val name: String,
    val country: String,
    val countryCode: String,
    val androidVersion: String,
    val cpuCores: Int,
    val ramMb: Int,
    val storageGb: Int,
    val rooted: Boolean,
    val status: DeviceStatus,
    val streamUrl: String? = null,
    val adbPort: Int? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val autoInstallFreeFire: Boolean = true,
    val proxy: String? = null
)

enum class DeviceStatus {
    CREATING, RUNNING, STOPPED, ERROR, INSTALLING
}

data class CountryOption(
    val code: String,
    val name: String,
    val flag: String
)

data class SpecPreset(
    val id: String,
    val label: String,
    val cores: Int,
    val ramMb: Int,
    val storageGb: Int
)

data class CreateDeviceRequest(
    val name: String,
    val countryCode: String,
    val androidVersion: String,
    val cores: Int,
    val ramMb: Int,
    val storageGb: Int,
    val rooted: Boolean = true,
    val autoInstallFreeFire: Boolean = true
)

data class ApiResponse<T>(
    val success: Boolean,
    val data: T? = null,
    val message: String? = null
)

data class DeviceListResponse(
    @SerializedName("devices") val devices: List<CloudDevice>
)

object Catalog {
    val countries = listOf(
        CountryOption("US", "United States", "🇺🇸"),
        CountryOption("IN", "India", "🇮🇳"),
        CountryOption("BR", "Brazil", "🇧🇷"),
        CountryOption("ID", "Indonesia", "🇮🇩"),
        CountryOption("PH", "Philippines", "🇵🇭"),
        CountryOption("TH", "Thailand", "🇹🇭"),
        CountryOption("VN", "Vietnam", "🇻🇳"),
        CountryOption("MY", "Malaysia", "🇲🇾"),
        CountryOption("SG", "Singapore", "🇸🇬"),
        CountryOption("JP", "Japan", "🇯🇵"),
        CountryOption("KR", "South Korea", "🇰🇷"),
        CountryOption("TW", "Taiwan", "🇹🇼"),
        CountryOption("HK", "Hong Kong", "🇭🇰"),
        CountryOption("GB", "United Kingdom", "🇬🇧"),
        CountryOption("DE", "Germany", "🇩🇪"),
        CountryOption("FR", "France", "🇫🇷"),
        CountryOption("TR", "Turkey", "🇹🇷"),
        CountryOption("RU", "Russia", "🇷🇺"),
        CountryOption("MX", "Mexico", "🇲🇽"),
        CountryOption("AR", "Argentina", "🇦🇷"),
        CountryOption("PK", "Pakistan", "🇵🇰"),
        CountryOption("BD", "Bangladesh", "🇧🇩"),
        CountryOption("NG", "Nigeria", "🇳🇬"),
        CountryOption("EG", "Egypt", "🇪🇬"),
        CountryOption("SA", "Saudi Arabia", "🇸🇦"),
        CountryOption("AE", "UAE", "🇦🇪"),
        CountryOption("AU", "Australia", "🇦🇺"),
        CountryOption("CA", "Canada", "🇨🇦")
    )

    val androidVersions = listOf("10", "11", "12", "13", "14", "15")

    val specs = listOf(
        SpecPreset("v08", "V08 Standard · 4GB", 8, 4096, 32),
        SpecPreset("v06", "V06 · 5.4GB", 8, 5504, 43),
        SpecPreset("v04", "V04 · 8GB", 8, 8192, 64),
        SpecPreset("v03", "V03 Flagship · 10.7GB", 8, 10956, 85),
        SpecPreset("custom", "Custom Unlimited", 16, 16384, 128)
    )
}
