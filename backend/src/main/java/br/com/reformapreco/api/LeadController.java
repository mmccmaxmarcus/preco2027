package br.com.reformapreco.api;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/leads")
public class LeadController {

    private final LeadRepository repository;

    public LeadController(LeadRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> criar(@Valid @RequestBody LeadRequest request) {
        if (!Cnpj.valido(request.cnpj())) {
            throw new IllegalArgumentException("CNPJ invalido.");
        }
        Lead lead = repository.save(new Lead(
                request.nome().trim(),
                request.email().trim().toLowerCase(),
                Cnpj.normalizar(request.cnpj()),
                request.empresa() == null ? null : request.empresa().trim()));
        return Map.of("id", lead.getId());
    }
}
