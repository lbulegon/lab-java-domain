package com.novaxis.lab.domain.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.novaxis.lab.domain.dto.DomainValidationResult;
import org.junit.jupiter.api.Test;

class DomainValidatorTest {

    @Test
    void shouldAcceptValidDomain() {
        DomainValidationResult result = DomainValidator.validate("Umbler.com");

        assertTrue(result.valid());
        assertEquals("umbler.com", result.normalizedDomain());
    }

    @Test
    void shouldRejectDomainWithoutTld() {
        DomainValidationResult result = DomainValidator.validate("localhost");

        assertFalse(result.valid());
    }

    @Test
    void shouldNormalizeProtocolAndWww() {
        DomainValidationResult result = DomainValidator.validate("https://www.example.com");

        assertTrue(result.valid());
        assertEquals("example.com", result.normalizedDomain());
    }
}
