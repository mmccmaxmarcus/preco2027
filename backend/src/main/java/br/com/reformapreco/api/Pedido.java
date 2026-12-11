package br.com.reformapreco.api;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

@Entity
@Table(name = "pedidos")
public class Pedido {

    public enum Status {
        PENDENTE,
        PAGO,
        ENTREGUE,
        CANCELADO
    }

    private static final SecureRandom RANDOM = new SecureRandom();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String email;
    private String cnpj;
    private BigDecimal valor;

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDENTE;

    private String asaasCheckoutId;
    private String checkoutUrl;

    @Lob
    private String simulacaoJson;

    private String downloadToken;
    private Instant tokenExpiraEm;

    private Instant criadoEm = Instant.now();
    private Instant pagoEm;

    protected Pedido() {
    }

    public Pedido(String email, String cnpj, BigDecimal valor) {
        this.email = email;
        this.cnpj = cnpj;
        this.valor = valor;
    }

    public void registrarCheckout(String id, String url) {
        this.asaasCheckoutId = id;
        this.checkoutUrl = url;
    }

    public void guardarSimulacao(String json) {
        this.simulacaoJson = json;
    }

    public void marcarPago() {
        this.status = Status.PAGO;
        this.pagoEm = Instant.now();
    }

    public void cancelar() {
        this.status = Status.CANCELADO;
    }

    /** Gera um token de download novo, com validade em dias. */
    public String gerarToken(int dias) {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        this.downloadToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        this.tokenExpiraEm = Instant.now().plus(dias, ChronoUnit.DAYS);
        return this.downloadToken;
    }

    public boolean tokenValido() {
        return downloadToken != null
                && tokenExpiraEm != null
                && Instant.now().isBefore(tokenExpiraEm);
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getCnpj() {
        return cnpj;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public Status getStatus() {
        return status;
    }

    public String getAsaasCheckoutId() {
        return asaasCheckoutId;
    }

    public String getCheckoutUrl() {
        return checkoutUrl;
    }

    public String getSimulacaoJson() {
        return simulacaoJson;
    }

    public String getDownloadToken() {
        return downloadToken;
    }

    public Instant getTokenExpiraEm() {
        return tokenExpiraEm;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getPagoEm() {
        return pagoEm;
    }
}
