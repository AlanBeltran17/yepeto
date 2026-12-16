package com.yepeto.solicitud;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface HistorialEstadoRepository extends JpaRepository<HistorialEstado, Long> {
    List<HistorialEstado> findBySolicitudIdOrderByFechaAsc(Long solicitudId);

    @Query("select h.solicitud.id, max(h.fecha) from HistorialEstado h group by h.solicitud.id")
    List<Object[]> ultimaFechaPorSolicitud();
}