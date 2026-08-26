package com.novaxis.lab.domain.service;

import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.net.whois.WhoisClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class WhoisService {

    private static final Logger log = LoggerFactory.getLogger(WhoisService.class);
    private static final int TIMEOUT_MS = 10_000;

    private static final Pattern[] ORGANIZATION_PATTERNS = {
            Pattern.compile("(?im)^organization:\\s*(.+)$"),
            Pattern.compile("(?im)^org-name:\\s*(.+)$"),
            Pattern.compile("(?im)^orgname:\\s*(.+)$"),
            Pattern.compile("(?im)^owner:\\s*(.+)$"),
            Pattern.compile("(?im)^descr:\\s*(.+)$")
    };

    public String lookupRaw(String query) {
        WhoisClient client = new WhoisClient();
        client.setDefaultTimeout(TIMEOUT_MS);
        try {
            client.connect(resolveWhoisHost(query));
            return client.query(query);
        } catch (IOException ex) {
            log.error("Erro na consulta WHOIS para {}", query, ex);
            throw new IllegalStateException("Erro ao consultar WHOIS: " + ex.getMessage(), ex);
        } finally {
            try {
                client.disconnect();
            } catch (IOException ignored) {
                // noop
            }
        }
    }

    private String resolveWhoisHost(String query) {
        if (query.matches("\\d{1,3}(\\.\\d{1,3}){3}")) {
            return "whois.arin.net";
        }
        return WhoisClient.DEFAULT_HOST;
    }

    public String extractOrganization(String rawWhois) {
        if (rawWhois == null || rawWhois.isBlank()) {
            return null;
        }

        for (Pattern pattern : ORGANIZATION_PATTERNS) {
            Matcher matcher = pattern.matcher(rawWhois);
            if (matcher.find()) {
                return matcher.group(1).trim();
            }
        }

        return null;
    }
}
