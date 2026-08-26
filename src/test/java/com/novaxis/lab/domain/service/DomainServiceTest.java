package com.novaxis.lab.domain.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import com.novaxis.lab.domain.dto.DnsQueryResult;
import com.novaxis.lab.domain.dto.DomainResponse;
import com.novaxis.lab.domain.model.DomainEntity;
import com.novaxis.lab.domain.repository.DomainRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DomainServiceTest {

    @Mock
    private DomainRepository domainRepository;

    @Mock
    private DnsService dnsService;

    @Mock
    private WhoisService whoisService;

    @InjectMocks
    private DomainService domainService;

    @Test
    void shouldReturnCachedDomainWhenTtlIsValid() {
        DomainEntity cached = new DomainEntity();
        cached.setId(1L);
        cached.setName("example.com");
        cached.setIp("93.184.216.34");
        cached.setHostedAt("Example Org");
        cached.setUpdatedAt(LocalDateTime.now());
        cached.setTtl(3600);
        cached.setWhoIs("whois-data");

        when(domainRepository.findByName("example.com")).thenReturn(Optional.of(cached));
        when(dnsService.queryNameServers("example.com")).thenReturn(List.of("ns1.example.com"));

        DomainResponse response = domainService.getDomain("example.com");

        assertNotNull(response);
        assertEquals("example.com", response.getName());
        assertEquals("93.184.216.34", response.getIp());
        assertEquals(1, response.getNameServers().size());
    }

    @Test
    void shouldReturnValidationErrorForBlankDomain() {
        DomainResponse response = domainService.getDomain("   ");

        assertEquals("Nome do domínio é obrigatório", response.getError());
    }
}
