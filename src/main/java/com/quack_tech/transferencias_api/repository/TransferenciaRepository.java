package com.quack_tech.transferencias_api.repository;

import com.quack_tech.transferencias_api.domain.Transferencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TransferenciaRepository extends JpaRepository<Transferencia, UUID> {
}
