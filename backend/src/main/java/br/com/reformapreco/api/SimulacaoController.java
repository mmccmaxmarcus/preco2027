package br.com.reformapreco.api;

import br.com.reformapreco.engine.RegraTributaria;
import br.com.reformapreco.engine.TabelaRegras;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class SimulacaoController {

    private final SimulacaoService service;

    public SimulacaoController(SimulacaoService service) {
        this.service = service;
    }

    @PostMapping("/simulacao")
    public SimulacaoResponse simular(@Valid @RequestBody SimulacaoRequest request) {
        return service.simular(request);
    }

    @GetMapping("/regras")
    public List<RegraTributaria> regras() {
        return TabelaRegras.todas();
    }
}
