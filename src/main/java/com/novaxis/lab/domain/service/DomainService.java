package com.novaxis.lab.domain.service;

import com.novaxis.lab.domain.dto.DnsQueryResult;
import com.novaxis.lab.domain.dto.DomainResponse;
import com.novaxis.lab.domain.dto.DomainValidationResult;
import com.novaxis.lab.domain.model.DomainEntity;
import com.novaxis.lab.domain.repository.DomainRepository;
import com.novaxis.lab.domain.util.DomainValidator;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DomainService {

    private static final Logger log = LoggerFactory.getLogger(DomainService.class);

    private final DomainRepository domainRepository;
    private final DnsService dnsService;
    private final WhoisService whoisService;

    public DomainService(
            DomainRepository domainRepository,
            DnsService dnsService,
            WhoisService whoisService
    ) {
        this.domainRepository = domainRepository;
        this.dnsService = dnsService;
        this.whoisService = whoisService;
    }

    @Transactional
    public DomainResponse getDomain(String domainName) {
        DomainValidationResult validation = DomainValidator.validate(domainName);
        if (!validation.valid()) {
            log.warn("Domínio inválido: {}", domainName);
            return DomainResponse.error(validation.errorMessage());
        }

        String normalized = validation.normalizedDomain();
        log.info("Consultando domínio: {}", normalized);

        DomainEntity domain = domainRepository.findByName(normalized).orElse(null);

        if (domain == null) {
            domain = queryAndPersist(normalized);
            if (domain == null) {
                return DomainResponse.error("Domínio '" + normalized + "' não encontrado");
            }
        } else if (isExpired(domain)) {
            log.info("TTL expirado para {}. Atualizando...", normalized);
            DomainEntity refreshed = refreshDomain(normalized, domain);
            if (refreshed != null) {
                domain = refreshed;
            }
        } else {
            log.debug("Retornando dados em cache para {}", normalized);
        }

        return toResponse(domain);
    }

    private boolean isExpired(DomainEntity domain) {
        long secondsSinceUpdate = Duration.between(domain.getUpdatedAt(), LocalDateTime.now()).getSeconds();
        return secondsSinceUpdate > domain.getTtl();
    }

    private DomainEntity queryAndPersist(String domainName) {
        DomainEntity queried = queryDomainInfo(domainName);
        if (queried == null) {
            return null;
        }
        return domainRepository.save(queried);
    }

    private DomainEntity refreshDomain(String domainName, DomainEntity existing) {
        DomainEntity updated = queryDomainInfo(domainName);
        if (updated == null) {
            log.warn("Falha ao atualizar {}. Mantendo cache.", domainName);
            return existing;
        }

        existing.setIp(updated.getIp());
        existing.setUpdatedAt(updated.getUpdatedAt());
        existing.setWhoIs(updated.getWhoIs());
        existing.setTtl(updated.getTtl());
        existing.setHostedAt(updated.getHostedAt());
        return domainRepository.save(existing);
    }

    private DomainEntity queryDomainInfo(String domainName) {
        try {
            String whoisRaw = whoisService.lookupRaw(domainName);
            DnsQueryResult dns = dnsService.queryARecord(domainName);

            if (!dns.hasRecord()) {
                log.warn("Sem registro A para {}", domainName);
                return null;
            }

            String hostedAt = Optional.ofNullable(whoisService.lookupRaw(dns.ipAddress()))
                    .map(whoisService::extractOrganization)
                    .orElse(null);

            DomainEntity entity = new DomainEntity();
            entity.setName(domainName);
            entity.setIp(dns.ipAddress());
            entity.setUpdatedAt(LocalDateTime.now());
            entity.setWhoIs(whoisRaw);
            entity.setTtl((int) dns.ttl());
            entity.setHostedAt(hostedAt);
            return entity;
        } catch (Exception ex) {
            log.error("Erro ao consultar informações de {}", domainName, ex);
            throw ex;
        }
    }

    private DomainResponse toResponse(DomainEntity domain) {
        DomainResponse response = new DomainResponse();
        response.setId(domain.getId());
        response.setName(domain.getName());
        response.setIp(domain.getIp());
        response.setUpdatedAt(domain.getUpdatedAt());
        response.setWhoIs(domain.getWhoIs());
        response.setTtl(domain.getTtl());
        response.setHostedAt(domain.getHostedAt());
        response.setNameServers(dnsService.queryNameServers(domain.getName()));
        return response;
    }
}
