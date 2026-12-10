package com.oryvex.oryvexsni

import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

object XrayConfigBuilder {
    fun build(
        socksPort: Int,
        shareLink: String,
        sniOverride: String,
        fragLength: String,
        fragInterval: String
    ): String {
        val len = fragLength.trim().ifEmpty { "10-30" }
        val intv = fragInterval.trim().ifEmpty { "10-20" }
        val link = shareLink.trim()

        val root = JSONObject()
        root.put("log", JSONObject().put("loglevel", "warning"))

        val inbounds = JSONArray().put(
            JSONObject()
                .put("tag", "socks-in")
                .put("listen", "127.0.0.1")
                .put("port", socksPort)
                .put("protocol", "socks")
                .put("settings", JSONObject().put("auth", "noauth").put("udp", true))
                .put("sniffing", JSONObject().put("enabled", true).put("destOverride", JSONArray().put("http").put("tls")))
        )
        root.put("inbounds", inbounds)

        val fragmentOutbound = JSONObject()
            .put("tag", "fragment")
            .put("protocol", "freedom")
            .put("settings", JSONObject()
                .put("domainStrategy", "UseIP")
                .put("fragment", JSONObject()
                    .put("packets", "tlshello")
                    .put("length", len)
                    .put("interval", intv)
                )
            )

        val outbounds = JSONArray()
        if (link.startsWith("vless://", ignoreCase = true) || link.startsWith("trojan://", ignoreCase = true)) {
            val uri = Uri.parse(link)
            val isVless = link.startsWith("vless://", ignoreCase = true)
            val userInfo = uri.userInfo ?: ""
            val host = uri.host ?: error("Missing host in share link")
            val port = if (uri.port > 0) uri.port else 443
            val security = uri.getQueryParameter("security") ?: "tls"
            val netType = uri.getQueryParameter("type") ?: "tcp"
            val sni = sniOverride.trim().ifEmpty { uri.getQueryParameter("sni") ?: host }
            val fp = uri.getQueryParameter("fp") ?: "chrome"

            val stream = JSONObject()
                .put("network", netType)
                .put("security", security)
                .put("sockopt", JSONObject().put("dialerProxy", "fragment"))

            if (security == "reality") {
                stream.put("realitySettings", JSONObject()
                    .put("serverName", sni)
                    .put("fingerprint", fp)
                    .put("publicKey", uri.getQueryParameter("pbk") ?: "")
                    .put("shortId", uri.getQueryParameter("sid") ?: "")
                    .put("spiderX", uri.getQueryParameter("spx") ?: "/")
                )
            } else if (security == "tls") {
                stream.put("tlsSettings", JSONObject()
                    .put("serverName", sni)
                    .put("fingerprint", fp)
                    .put("allowInsecure", true)
                )
            }

            if (netType == "ws") {
                stream.put("wsSettings", JSONObject()
                    .put("path", uri.getQueryParameter("path") ?: "/")
                    .put("headers", JSONObject().put("Host", uri.getQueryParameter("host") ?: sni))
                )
            } else if (netType == "grpc") {
                stream.put("grpcSettings", JSONObject()
                    .put("serviceName", uri.getQueryParameter("serviceName") ?: "")
                )
            } else if (netType == "xhttp" || netType == "splithttp") {
                stream.put("xhttpSettings", JSONObject()
                    .put("path", uri.getQueryParameter("path") ?: "/")
                    .put("host", uri.getQueryParameter("host") ?: sni)
                )
            }

            val proxyOut = JSONObject()
                .put("tag", "proxy")
                .put("protocol", if (isVless) "vless" else "trojan")
                .put("streamSettings", stream)

            if (isVless) {
                val user = JSONObject()
                    .put("id", userInfo)
                    .put("encryption", uri.getQueryParameter("encryption") ?: "none")
                val flow = uri.getQueryParameter("flow")
                if (!flow.isNullOrEmpty()) user.put("flow", flow)
                proxyOut.put("settings", JSONObject().put("vnext", JSONArray().put(
                    JSONObject().put("address", host).put("port", port).put("users", JSONArray().put(user))
                )))
            } else {
                proxyOut.put("settings", JSONObject().put("servers", JSONArray().put(
                    JSONObject().put("address", host).put("port", port).put("password", userInfo)
                )))
            }

            outbounds.put(proxyOut)
            outbounds.put(fragmentOutbound)
        } else {
            outbounds.put(fragmentOutbound)
        }

        root.put("outbounds", outbounds)
        return root.toString(2)
    }
}
