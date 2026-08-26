package com.novaxis.lab.domain.service;

import com.novaxis.lab.domain.dto.DnsQueryResult;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.xbill.DNS.Lookup;
import org.xbill.DNS.NSRecord;
import org.xbill.DNS.Record;
import org.xbill.DNS.SimpleResolver;
import org.xbill.DNS.Type;
import org.xbill.DNS.ARecord;

@Service
public class DnsService {

    private static final Logger log = LoggerFactory.getLogger(DnsService.class);
    private static final int TIMEOUT_SECONDS = 5;

    public DnsQueryResult queryARecord(String domain) {
        try {
            Lookup lookup = createLookup(domain, Type.A);
            Record[] answers = lookup.run();

            if (lookup.getResult() != Lookup.SUCCESSFUL || answers == null || answers.length == 0) {
                log.warn("Nenhum registro A encontrado para: {}", domain);
                return DnsQueryResult.empty();
            }

            ARecord record = (ARecord) answers[0];
            String ip = record.getAddress().getHostAddress();
            if (ip == null || ip.isBlank()) {
                return DnsQueryResult.empty();
            }

            return new DnsQueryResult(true, ip, record.getTTL());
        } catch (Exception ex) {
            log.error("Erro ao consultar DNS A para {}", domain, ex);
            throw new IllegalStateException("Erro ao consultar DNS: " + ex.getMessage(), ex);
        }
    }

    public List<String> queryNameServers(String domain) {
        try {
            Lookup lookup = createLookup(domain, Type.NS);
            Record[] answers = lookup.run();

            if (lookup.getResult() != Lookup.SUCCESSFUL || answers == null) {
                return List.of();
            }

            List<String> nameServers = new ArrayList<>();
            for (Record answer : answers) {
                if (answer instanceof NSRecord nsRecord) {
                    nameServers.add(nsRecord.getTarget().toString(true));
                }
            }
            return nameServers;
        } catch (Exception ex) {
            log.warn("Erro ao consultar Name Servers para {}: {}", domain, ex.getMessage());
            return List.of();
        }
    }

    private Lookup createLookup(String domain, int type) throws Exception {
        Lookup lookup = new Lookup(domain, type);
        SimpleResolver resolver = new SimpleResolver();
        resolver.setTimeout(TIMEOUT_SECONDS);
        lookup.setResolver(resolver);
        return lookup;
    }
}
