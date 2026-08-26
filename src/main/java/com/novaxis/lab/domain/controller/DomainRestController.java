package com.novaxis.lab.domain.controller;

import com.novaxis.lab.domain.dto.DomainResponse;
import com.novaxis.lab.domain.service.DomainService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class DomainRestController {

    private static final Logger log = LoggerFactory.getLogger(DomainRestController.class);

    private final DomainService domainService;

    public DomainRestController(DomainService domainService) {
        this.domainService = domainService;
    }

    @GetMapping("/domain/{domainName}")
    public ResponseEntity<?> getDomain(@PathVariable String domainName) {
        DomainResponse response = domainService.getDomain(domainName);

        if (response.getError() != null) {
            if (response.getError().contains("não encontrado")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorBody(response.getError()));
            }
            return ResponseEntity.badRequest().body(new ErrorBody(response.getError()));
        }

        return ResponseEntity.ok(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorBody> handleUnexpected(Exception ex) {
        log.error("Erro interno ao processar consulta", ex);
        return ResponseEntity.internalServerError()
                .body(new ErrorBody("Erro interno ao processar a requisição"));
    }

    public record ErrorBody(String error) {
    }
}
