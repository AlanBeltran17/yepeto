package com.yepeto.fabricacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AvanceFabricacionRepository extends JpaRepository<AvanceFabricacion, Long> {
    List<AvanceFabricacion> findByFabricacionIdOrderByFechaDesc(Long fabricacionId);
}