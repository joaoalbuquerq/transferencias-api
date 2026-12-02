package com.quack_tech.transferencias_api.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class Transferencia {

    private UUID id;
    private Integer contaOrigem;
    private Integer contaDestino;
    private BigDecimal valor;
    private Instant criadoEm;
    private String comprovanteKey;

    public Integer getContaOrigem() {
        return contaOrigem;
    }

    public void setContaOrigem(Integer contaOrigem) {
        this.contaOrigem = contaOrigem;
    }

    public Integer getContaDestino() {
        return contaDestino;
    }

    public void setContaDestino(Integer contaDestino) {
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
