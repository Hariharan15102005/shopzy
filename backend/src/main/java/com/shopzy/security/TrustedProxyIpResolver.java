package com.shopzy.security;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import org.springframework.security.web.util.matcher.IpAddressMatcher;

/**
 * Resolves the originating client IP safely behind trusted reverse proxies.
 * Ignores X-Forwarded-For / X-Real-IP headers from untrusted direct peers.
 */
public final class TrustedProxyIpResolver {

    private final List<IpAddressMatcher> trustedProxyMatchers;

    public TrustedProxyIpResolver(String trustedProxiesRaw) {
        this.trustedProxyMatchers = parseMatchers(trustedProxiesRaw);
    }

    public String resolveClientIp(HttpServletRequest request) {
        String remoteAddr = request.getRemoteAddr() != null ? request.getRemoteAddr().trim() : "unknown";
        if (!isTrustedProxy(remoteAddr)) {
            return remoteAddr;
        }

        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank() && realIp.length() <= 64) {
            return realIp.trim();
        }

        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isBlank()) {
            // Walk right-to-left skipping trusted proxies to resist client-injected left-hand headers
            String[] parts = xff.split(",");
            for (int i = parts.length - 1; i >= 0; i--) {
                String candidate = parts[i].trim();
                if (!candidate.isEmpty() && candidate.length() <= 64 && !isTrustedProxy(candidate)) {
                    return candidate;
                }
            }
            String last = parts[parts.length - 1].trim();
            if (!last.isEmpty() && last.length() <= 64) {
                return last;
            }
        }
        return remoteAddr;
    }

    public boolean isTrustedProxy(String ip) {
        for (IpAddressMatcher matcher : trustedProxyMatchers) {
            try {
                if (matcher.matches(ip)) {
                    return true;
                }
            } catch (IllegalArgumentException ignored) {
                // Non-IP value cannot match trusted proxy CIDR
            }
        }
        return false;
    }

    private static List<IpAddressMatcher> parseMatchers(String raw) {
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        return Arrays.stream(raw.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(IpAddressMatcher::new)
                .toList();
    }
}
