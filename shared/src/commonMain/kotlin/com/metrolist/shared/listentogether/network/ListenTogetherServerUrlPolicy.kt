package com.metrolist.shared.listentogether.network


private val WEB_SOCKET_URL =
    Regex(
        pattern = "^(wss?)://(\\[[^]]+]|[^/:?#]+)(?::([0-9]{1,5}))?(?:[/?#].*)?$",
        option = RegexOption.IGNORE_CASE,
    )

fun isAllowedListenTogetherServerUrl(url: String): Boolean {
    val match = WEB_SOCKET_URL.matchEntire(url.trim()) ?: return false
    val host = match.groupValues[2].removePrefix("[").removeSuffix("]")
    if (
        !match.groupValues[1].equals("wss", ignoreCase = true) &&
        !host.equals("localhost", ignoreCase = true) &&
        host != "127.0.0.1" && host != "::1" &&
        !isPrivateLanHost(host)
    ) {
        return false
    }
    return match.groupValues[3].toIntOrNull()?.let { it in 1..65535 } != false
}

private fun isPrivateLanHost(value: String): Boolean = isDeviceConnectHost(value, allowLoopback = false)

private fun isDeviceConnectHost(
    value: String,
    allowLoopback: Boolean,
): Boolean {
    val host = value.substringBefore('%')
    if ('%' in value) {
        val zone = value.substringAfter('%')
        if (':' !in host || zone.isEmpty() || zone.any { !it.isLetterOrDigit() && it !in "._-" }) return false
    }
    val ipv4 = host.split('.')
    if (
        ipv4.size == 4 &&
        ipv4.all { part ->
            part.isNotEmpty() &&
                part.all(Char::isDigit) &&
                (part == "0" || !part.startsWith('0')) &&
                part.toIntOrNull()?.let { it in 0..255 } == true
        }
    ) {
        val first = ipv4[0].toInt()
        val second = ipv4[1].toInt()
        return first == 10 || (first == 172 && second in 16..31) || (first == 192 && second == 168) ||
            (first == 100 && second in 64..127) || (allowLoopback && first == 127)
    }
    if (':' !in host || host.any { it !in "0123456789abcdefABCDEF:" }) return false
    val halves = host.split("::")
    if (halves.size > 2) return false
    val hextets = halves.flatMap { if (it.isEmpty()) emptyList() else it.split(':') }
    if (hextets.any { it.length !in 1..4 }) return false
    if (if (halves.size == 2) hextets.size !in 1..7 else hextets.size != 8) return false
    if (allowLoopback && host.substringAfterLast(':').toIntOrNull(16) == 1 &&
        hextets.dropLast(1).all { it.toInt(16) == 0 }
    ) {
        return true
    }
    val firstHextet = host.substringBefore(':').toIntOrNull(16) ?: return false
    return firstHextet and 0xfe00 == 0xfc00 || firstHextet and 0xffc0 == 0xfe80
}
