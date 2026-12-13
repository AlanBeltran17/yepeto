package com.yepeto.solicitud;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {
    Optional<Solicitud> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    @Query("select s from Solicitud s join fetch s.cliente left join fetch s.producto order by s.fechaRegistro desc")
    List<Solicitud> findAllConDetalle();
}