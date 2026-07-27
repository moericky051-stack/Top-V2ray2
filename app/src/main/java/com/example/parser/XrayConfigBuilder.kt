package com.example.parser

import com.example.model.AppSettings
import com.example.model.VlessConfig
import org.json.JSONArray
import org.json.JSONObject

object XrayConfigBuilder {

    fun buildJsonConfig(config: VlessConfig, settings: AppSettings): String {
        val root = JSONObject()

        // 1. Log configuration
        val log = JSONObject().apply {
            put("loglevel", "warning")
        }
        root.put("log", log)

        // 2. DNS configuration
        val dns = JSONObject().apply {
            val servers = JSONArray()
            servers.put(settings.primaryDns)
            if (settings.secondaryDns.isNotBlank()) {
                servers.put(settings.secondaryDns)
            }
            servers.put("1.1.1.1")
            servers.put("8.8.8.8")
            put("servers", servers)
        }
        root.put("dns", dns)

        // 3. Inbounds configuration
        val inbounds = JSONArray()

        // SOCKS inbound
        val socksInbound = JSONObject().apply {
            put("tag", "socks-in")
            put("port", settings.socksPort)
            put("listen", "127.0.0.1")
            put("protocol", "socks")
            val settingsObj = JSONObject().apply {
                put("auth", "noauth")
                put("udp", true)
            }
            put("settings", settingsObj)
        }
        inbounds.put(socksInbound)

        // HTTP inbound
        val httpInbound = JSONObject().apply {
            put("tag", "http-in")
            put("port", settings.httpPort)
            put("listen", "127.0.0.1")
            put("protocol", "http")
            inbounds.put(this)
        }

        root.put("inbounds", inbounds)

        // 4. Outbounds configuration
        val outbounds = JSONArray()

        // VLESS outbound
        val vlessOutbound = JSONObject().apply {
            put("tag", "proxy")
            put("protocol", "vless")

            // VLESS settings
            val vnextArray = JSONArray()
            val serverObj = JSONObject().apply {
                put("address", config.address)
                put("port", config.port)

                val usersArray = JSONArray()
                val userObj = JSONObject().apply {
                    put("id", config.id)
                    put("encryption", if (config.encryption.isNotBlank()) config.encryption else "none")
                    if (config.flow.isNotBlank()) {
                        put("flow", config.flow)
                    }
                }
                usersArray.put(userObj)
                put("users", usersArray)
            }
            vnextArray.put(serverObj)

            val vlessSettings = JSONObject().apply {
                put("vnext", vnextArray)
            }
            put("settings", vlessSettings)

            // StreamSettings
            val streamSettings = JSONObject().apply {
                val network = if (config.transport.isNotBlank()) config.transport else "tcp"
                put("network", network)

                val security = if (config.security.isNotBlank()) config.security else "tls"
                put("security", security)

                // TLS settings
                if (security == "tls" || security == "reality") {
                    val tlsSettings = JSONObject().apply {
                        val serverName = when {
                            config.sni.isNotBlank() -> config.sni
                            config.host.isNotBlank() -> config.host
                            else -> config.address
                        }
                        put("serverName", serverName)
                        put("allowInsecure", false)
                    }
                    put("tlsSettings", tlsSettings)
                }

                // Transport settings
                when (network) {
                    "ws" -> {
                        val wsSettings = JSONObject().apply {
                            if (config.path.isNotBlank()) {
                                put("path", config.path)
                            } else {
                                put("path", "/")
                            }
                            if (config.host.isNotBlank() || config.sni.isNotBlank()) {
                                val headers = JSONObject()
                                headers.put("Host", if (config.host.isNotBlank()) config.host else config.sni)
                                put("headers", headers)
                            }
                        }
                        put("wsSettings", wsSettings)
                    }
                    "grpc" -> {
                        val grpcSettings = JSONObject().apply {
                            if (config.serviceName.isNotBlank()) {
                                put("serviceName", config.serviceName)
                            } else if (config.path.isNotBlank()) {
                                put("serviceName", config.path)
                            }
                            put("multiMode", false)
                        }
                        put("grpcSettings", grpcSettings)
                    }
                    "tcp" -> {
                        if (config.host.isNotBlank()) {
                            val tcpSettings = JSONObject().apply {
                                val header = JSONObject().apply {
                                    put("type", "http")
                                    val request = JSONObject().apply {
                                        if (config.path.isNotBlank()) put("path", JSONArray().put(config.path))
                                        val headers = JSONObject().apply {
                                            put("Host", JSONArray().put(config.host))
                                        }
                                        put("headers", headers)
                                    }
                                    put("request", request)
                                }
                                put("header", header)
                            }
                            put("tcpSettings", tcpSettings)
                        }
                    }
                }
            }
            put("streamSettings", streamSettings)
        }
        outbounds.put(vlessOutbound)

        // Direct outbound
        val directOutbound = JSONObject().apply {
            put("tag", "direct")
            put("protocol", "freedom")
            put("settings", JSONObject())
        }
        outbounds.put(directOutbound)

        // Block outbound
        val blockOutbound = JSONObject().apply {
            put("tag", "block")
            put("protocol", "blackhole")
            put("settings", JSONObject())
        }
        outbounds.put(blockOutbound)

        root.put("outbounds", outbounds)

        // 5. Routing rules
        val routing = JSONObject().apply {
            put("domainStrategy", "IPIfNonMatch")
            val rules = JSONArray()

            // Direct rule for local IPs
            val localRule = JSONObject().apply {
                put("type", "field")
                put("ip", JSONArray().put("geojson:private").put("127.0.0.1/32"))
                put("outboundTag", "direct")
            }
            rules.put(localRule)

            put("rules", rules)
        }
        root.put("routing", routing)

        return root.toString(2)
    }
}
