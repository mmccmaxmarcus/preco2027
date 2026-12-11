package br.com.reformapreco.api;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "pedidos")
public class Pedido {

    public enum Status {
        PENDENTE,
        PAGO,
        ENTREGUE,
        CANCELADO
    }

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

    public void marcarPago() {
        this.status = Status.PAGO;
        this.pagoEm = Instant.now();
    }

    public void cancelar() {
        this.status = Status.CANCELADO;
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

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getPagoEm() {
        return pagoEm;
    }
}
