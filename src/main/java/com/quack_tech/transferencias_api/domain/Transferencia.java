package com.quack_tech.transferencias_api.domain;

import com.quack_tech.transferencias_api.dto.TransferenciaRequest;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.hibernate.annotations.CreationTimestamp;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
public class Transferencia implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String contaOrigem;
    private String contaDestino;
    private BigDecimal valor;

    @CreationTimestamp
    private Instant criadoEm;
    private String comprovanteKey;

    public Transferencia(String contaOrigem, String contaDestino, BigDecimal valor) {
        this.contaOrigem = contaOrigem;
        this.contaDestino = contaDestino;
        this.valor = valor;
    }

    public Transferencia(UUID id, String contaOrigem, String contaDestino, BigDecimal valor, Instant criadoEm, String comprovanteKey) {
        this.id = id;
        this.contaOrigem = contaOrigem;
        this.contaDestino = contaDestino;
        this.valor = valor;
        this.criadoEm = criadoEm;
        this.comprovanteKey = comprovanteKey;
    }

    public Transferencia() {
    }

    public String getContaOrigem() {
        return contaOrigem;
    }

    public void setContaOrigem(String contaOrigem) {
        this.contaOrigem = contaOrigem;
    }

    public String getContaDestino() {
        return contaDestino;
    }

    public void setContaDestino(String contaDestino) {
        this.contaDestino = contaDestino;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(Instant criadoEm) {
        this.criadoEm = criadoEm;
    }

    public String getComprovanteKey() {
        return comprovanteKey;
    }

    public void setComprovanteKey(String comprovanteKey) {
        this.comprovanteKey = comprovanteKey;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }
}
