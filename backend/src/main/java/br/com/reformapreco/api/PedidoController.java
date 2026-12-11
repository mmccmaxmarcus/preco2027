package br.com.reformapreco.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
public class PedidoController {

    private static final Logger log = LoggerFactory.getLogger(PedidoController.class);

    private final PedidoRepository repository;
    private final PagamentoProperties pagamento;
    private final AsaasClient asaas;
    private final ObjectMapper objectMapper;
    private final String appUrl;

    public PedidoController(PedidoRepository repository,
                            PagamentoProperties pagamento,
                            AsaasClient asaas,
                            ObjectMapper objectMapper,
                            @Value("${app.url:http://localhost:8080}") String appUrl) {
        this.repository = repository;
        this.pagamento = pagamento;
        this.asaas = asaas;
        this.objectMapper = objectMapper;
        this.appUrl = appUrl;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse criar(@Valid @RequestBody PedidoRequest request) {
        if (!Cnpj.valido(request.cnpj())) {
            throw new IllegalArgumentException("CNPJ invalido.");
        }

        Pedido pedido = repository.save(new Pedido(
                request.email().trim().toLowerCase(),
                Cnpj.normalizar(request.cnpj()),
                pagamento.valorRelatorio()));

        if (request.simulacao() != null) {
            try {
                pedido.guardarSimulacao(objectMapper.writeValueAsString(request.simulacao()));
                repository.save(pedido);
            } catch (Exception e) {
                log.warn("Nao foi possivel guardar a simulacao do pedido {}: {}", pedido.getId(), e.getMessage());
            }
        } else {
            log.warn("Pedido {} criado sem simulacao; relatorio nao podera ser gerado.", pedido.getId());
        }

        String link = linkEstatico();

        if (asaas.configurado()) {
            AsaasClient.CheckoutCriado checkout = asaas.criarCheckout(pedido, pagamento.frontendUrl());
            if (checkout != null) {
                pedido.registrarCheckout(checkout.id(), checkout.link());
                repository.save(pedido);
                link = checkout.link();
            } else {
                log.warn("Checkout Asaas nao criado para o pedido {}; usando fallback", pedido.getId());
            }
        }

        return new PedidoResponse(pedido.getId(), pedido.getValor(), link, mensagem(link));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PedidoStatusResponse> status(@PathVariable Long id) {
        return repository.findById(id)
                .map(pedido -> {
                    boolean pago = pedido.getStatus() == Pedido.Status.PAGO
                            || pedido.getStatus() == Pedido.Status.ENTREGUE;
                    String downloadUrl = pago && pedido.tokenValido()
                            ? appUrl + "/api/relatorios/" + pedido.getDownloadToken()
                            : null;
                    return ResponseEntity.ok(new PedidoStatusResponse(
                            pedido.getId(),
                            pedido.getStatus().name(),
                            pedido.getValor(),
                            pago,
                            downloadUrl));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private String linkEstatico() {
        String link = pagamento.linkCheckout();
        return link == null || link.isBlank() ? null : link;
    }

    private String mensagem(String link) {
        if (link != null) {
            return "Pedido registrado. Redirecionando para o pagamento.";
        }
        String pix = pagamento.pixChave();
        if (pix != null && !pix.isBlank()) {
            return "Pedido registrado. Pague via Pix na chave " + pix
                    + " e envie o comprovante para receber o relatorio.";
        }
        return "Pedido registrado. Enviaremos o link de pagamento para o e-mail informado.";
    }
}
