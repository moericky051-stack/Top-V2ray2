package com.example.model

data class AppSettings(
    val autoReconnect: Boolean = true,
    val startOnBoot: Boolean = false,
    val primaryDns: String = "1.1.1.1",
    val secondaryDns: String = "8.8.8.8",
    val splitTunnelEnabled: Boolean = false,
    val splitTunnelMode: String = "BYPASS", // BYPASS or ONLY_SELECTED
    val selectedPackages: Set<String> = emptySet(),
    val socksPort: Int = 10808,
    val httpPort: Int = 10809,
    val adMobEnabled: Boolean = true,
    val bannerAdUnitId: String = "ca-app-pub-3940256099942544/6300978111", // Test Banner ID
    val rewardedAdUnitId: String = "ca-app-pub-3940256099942544/5224354917" // Test Rewarded ID
)
