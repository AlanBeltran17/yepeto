package com.yepeto.solicitud;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SolicitudRepository extends JpaRepository<Solicitud, Long> {
    Optional<Solicitud> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    @Query("select s from Solicitud s join fetch s.cliente left join fetch s.producto order by s.fechaRegistro desc")
    List<Solicitud> findAllConDetalle();

    @Query("select s from Solicitud s left join fetch s.producto where s.cliente.id = :clienteId order by s.fechaRegistro desc")
    List<Solicitud> findByClienteConProducto(@Param("clienteId") Long clienteId);

    @Query("select s.cliente.id, count(s) from Solicitud s group by s.cliente.id")
    List<Object[]> contarPorCliente();
}