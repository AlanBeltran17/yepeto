package com.yepeto.instalacion;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InstalacionRepository extends JpaRepository<Instalacion, Long> {
    Optional<Instalacion> findByPedidoId(Long pedidoId);
}