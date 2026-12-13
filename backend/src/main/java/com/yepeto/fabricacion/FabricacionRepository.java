package com.yepeto.fabricacion;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FabricacionRepository extends JpaRepository<Fabricacion, Long> {
    Optional<Fabricacion> findByPedidoId(Long pedidoId);
}