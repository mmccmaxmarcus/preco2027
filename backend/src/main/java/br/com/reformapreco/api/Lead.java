package br.com.reformapreco.api;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "leads")
public class Lead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String email;
    private String cnpj;
    private String empresa;
    private Instant criadoEm = Instant.now();

    protected Lead() {
    }

    public Lead(String nome, String email, String cnpj, String empresa) {
        this.nome = nome;
        this.email = email;
        this.cnpj = cnpj;
        this.empresa = empresa;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getCnpj() {
        return cnpj;
    }

    public String getEmpresa() {
        return empresa;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
