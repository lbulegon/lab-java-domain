package com.novaxis.lab.domain.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class DomainResponse {

    private Long id;
    private String name;
    private String ip;
    private LocalDateTime updatedAt;
    private String whoIs;
    private Integer ttl;
    private String hostedAt;
    private List<String> nameServers = new ArrayList<>();
    private String error;

    public static DomainResponse error(String message) {
        DomainResponse response = new DomainResponse();
        response.setError(message);
        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getWhoIs() {
        return whoIs;
    }

    public void setWhoIs(String whoIs) {
        this.whoIs = whoIs;
    }

    public Integer getTtl() {
        return ttl;
    }

    public void setTtl(Integer ttl) {
        this.ttl = ttl;
    }

    public String getHostedAt() {
        return hostedAt;
    }

    public void setHostedAt(String hostedAt) {
        this.hostedAt = hostedAt;
    }

    public List<String> getNameServers() {
        return nameServers;
    }

    public void setNameServers(List<String> nameServers) {
        this.nameServers = nameServers;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
