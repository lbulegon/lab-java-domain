package com.novaxis.lab.domain.dto;

public record DomainValidationResult(
        boolean valid,
        String errorMessage,
        String normalizedDomain
) {
    public static DomainValidationResult invalid(String message) {
        return new DomainValidationResult(false, message, null);
    }

    public static DomainValidationResult ok(String normalizedDomain) {
        return new DomainValidationResult(true, null, normalizedDomain);
    }
}
