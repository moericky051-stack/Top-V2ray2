package com.example.parser

import android.net.Uri
import com.example.model.VlessConfig
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object VlessParser {

    fun parse(vlessUrl: String): VlessConfig? {
        val trimmed = vlessUrl.trim()
        if (!trimmed.startsWith("vless://", ignoreCase = true)) {
            return null
        }

        try {
            val uri = Uri.parse(trimmed)
            val userInfo = uri.userInfo ?: return null
            val uuid = userInfo
            val hostAddress = uri.host ?: return null
            val port = if (uri.port != -1) uri.port else 443
            val remark = try {
                if (!uri.fragment.isNullOrEmpty()) {
                    URLDecoder.decode(uri.fragment, StandardCharsets.UTF_8.name())
                } else {
                    "$hostAddress:$port"
                }
            } catch (e: Exception) {
                "$hostAddress:$port"
            }

            val transport = uri.getQueryParameter("type") ?: uri.getQueryParameter("net") ?: "tcp"
            val security = uri.getQueryParameter("security") ?: "tls"
            val sni = uri.getQueryParameter("sni") ?: ""
            val hostHeader = uri.getQueryParameter("host") ?: ""
            val path = uri.getQueryParameter("path") ?: ""
            val serviceName = uri.getQueryParameter("serviceName") ?: uri.getQueryParameter("servicename") ?: ""
            val flow = uri.getQueryParameter("flow") ?: ""
            val encryption = uri.getQueryParameter("encryption") ?: "none"

            return VlessConfig(
                id = uuid,
                remark = remark,
                address = hostAddress,
                port = port,
                transport = transport,
                security = security,
                sni = sni,
                host = hostHeader,
                path = path,
                serviceName = serviceName,
                flow = flow,
                encryption = encryption
            )
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun toUrl(config: VlessConfig): String {
        val encodedRemark = try {
            URLEncoder.encode(config.remark, StandardCharsets.UTF_8.name())
        } catch (e: Exception) {
            config.remark
        }

        val builder = StringBuilder("vless://")
            .append(config.id)
            .append("@")
            .append(config.address)
            .append(":")
            .append(config.port)
            .append("?type=").append(config.transport)
            .append("&security=").append(config.security)

        if (config.sni.isNotEmpty()) {
            builder.append("&sni=").append(config.sni)
        }
        if (config.host.isNotEmpty()) {
            builder.append("&host=").append(config.host)
        }
        if (config.path.isNotEmpty()) {
            builder.append("&path=").append(try { URLEncoder.encode(config.path, StandardCharsets.UTF_8.name()) } catch(e: Exception) { config.path })
        }
        if (config.serviceName.isNotEmpty()) {
            builder.append("&serviceName=").append(config.serviceName)
        }
        if (config.flow.isNotEmpty()) {
            builder.append("&flow=").append(config.flow)
        }
        if (config.encryption.isNotEmpty() && config.encryption != "none") {
            builder.append("&encryption=").append(config.encryption)
        }

        builder.append("#").append(encodedRemark)
        return builder.toString()
    }
}
