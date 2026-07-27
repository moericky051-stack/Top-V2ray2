package com.example.model

data class VlessConfig(
    val id: String, // UUID
    val remark: String = "VLESS Server",
    val address: String,
    val port: Int = 443,
    val transport: String = "tcp", // tcp, ws, grpc
    val security: String = "tls",  // tls, none, reality
    val sni: String = "",
    val host: String = "",
    val path: String = "",
    val serviceName: String = "", // for gRPC
    val flow: String = "",
    val encryption: String = "none"
)
