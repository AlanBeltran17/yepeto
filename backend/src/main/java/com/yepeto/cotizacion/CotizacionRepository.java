package com.yepeto.cotizacion;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CotizacionRepository extends JpaRepository<Cotizacion, Long> {
    List<Cotizacion> findBySolicitudIdOrderByFechaDesc(Long solicitudId);

    @Query("select c.solicitud.id, c.monto from Cotizacion c where c.estado = :estado")
    List<Object[]> montosPorEstado(@Param("estado") EstadoCotizacion estado);
}