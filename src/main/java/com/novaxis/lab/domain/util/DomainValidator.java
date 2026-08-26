package com.novaxis.lab.domain.util;

import com.novaxis.lab.domain.dto.DomainValidationResult;
import java.util.regex.Pattern;

public final class DomainValidator {

    private static final Pattern DOMAIN_PATTERN = Pattern.compile(
            "^([a-z0-9]([a-z0-9-]*[a-z0-9])?\\.)+[a-z]{2,}$",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern LABEL_PATTERN = Pattern.compile(
            "^[a-z0-9-]+$",
            Pattern.CASE_INSENSITIVE
    );

    private DomainValidator() {
    }

    public static DomainValidationResult validate(String domain) {
        if (domain == null || domain.isBlank()) {
            return DomainValidationResult.invalid("Nome do domínio é obrigatório");
        }

        String trimmed = domain.trim();
        trimmed = trimmed.replaceFirst("(?i)^https?://", "");
        trimmed = trimmed.replaceFirst("(?i)^www\\.", "");

        if (trimmed.contains(" ") || trimmed.contains("\t")) {
            return DomainValidationResult.invalid("O domínio não pode conter espaços");
        }

        if (trimmed.startsWith(".") || trimmed.endsWith(".")) {
            return DomainValidationResult.invalid("O domínio não pode começar ou terminar com ponto");
        }

        if (trimmed.contains("..")) {
            return DomainValidationResult.invalid("O domínio não pode conter pontos consecutivos");
        }

        if (trimmed.startsWith("-") || trimmed.endsWith("-")) {
            return DomainValidationResult.invalid("O domínio não pode começar ou terminar com hífen");
        }

        if (!DOMAIN_PATTERN.matcher(trimmed).matches()) {
            return DomainValidationResult.invalid(
                    "Formato de domínio inválido. Por favor, digite um domínio completo (ex: umbler.com)"
            );
        }

        String[] parts = trimmed.split("\\.");
        if (parts.length < 2) {
            return DomainValidationResult.invalid(
                    "Formato de domínio inválido. O domínio deve ter pelo menos um ponto separando o nome do TLD"
            );
        }

        String tld = parts[parts.length - 1];
        if (tld.length() < 2) {
            return DomainValidationResult.invalid(
                    "Formato de domínio inválido. A extensão do domínio deve ter pelo menos 2 caracteres"
            );
        }

        for (int i = 0; i < parts.length - 1; i++) {
            String part = parts[i];
            if (part.isBlank() || "-".equals(part) || !LABEL_PATTERN.matcher(part).matches()) {
                return DomainValidationResult.invalid(
                        "Formato de domínio inválido. Cada parte do domínio deve conter apenas letras, números e hífens"
                );
            }
        }

        return DomainValidationResult.ok(trimmed.toLowerCase());
    }
}
