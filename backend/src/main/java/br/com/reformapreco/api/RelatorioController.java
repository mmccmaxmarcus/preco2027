package br.com.reformapreco.api;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

/**
 * Entrega o relatorio com link assinado por token (com validade).
 */
@RestController
@RequestMapping("/api/relatorios")
public class RelatorioController {

    private final PedidoRepository repository;
    private final RelatorioService relatorioService;

    public RelatorioController(PedidoRepository repository, RelatorioService relatorioService) {
        this.repository = repository;
        this.relatorioService = relatorioService;
    }

    @GetMapping("/{token}")
    public ResponseEntity<byte[]> pdf(@PathVariable String token) {
        return porToken(token).map(resposta -> {
            byte[] pdf = relatorioService.gerarPdf(resposta.pedido());
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=relatorio-preco-2027.pdf")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(pdf);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{token}/csv")
    public ResponseEntity<byte[]> csv(@PathVariable String token) {
        return porToken(token).map(resposta -> {
            byte[] csv = relatorioService.gerarCsv(resposta.pedido()).getBytes(StandardCharsets.UTF_8);
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=relatorio-preco-2027.csv")
                    .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                    .body(csv);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    private java.util.Optional<Resposta> porToken(String token) {
        return repository.findByDownloadToken(token)
                .filter(Pedido::tokenValido)
                .map(Resposta::new);
    }

    private record Resposta(Pedido pedido) {
    }
}
