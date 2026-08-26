package com.novaxis.lab.domain.dto;

public record DnsQueryResult(
        boolean hasRecord,
        String ipAddress,
        long ttl
) {
    public static DnsQueryResult empty() {
        return new DnsQueryResult(false, null, 0);
    }
}
