package com.yepeto.pedido;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.yepeto.solicitud.EstadoTrabajo;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @Query("select p from Pedido p join fetch p.cotizacion c join fetch c.solicitud s "
         + "join fetch s.cliente left join fetch s.producto "
         + "where s.estado in :estados order by p.fechaRegistro")
    List<Pedido> findBySolicitudEstados(@Param("estados") Collection<EstadoTrabajo> estados);

    @Query("select p from Pedido p where p.cotizacion.solicitud.id = :solicitudId")
    Optional<Pedido> findBySolicitudId(@Param("solicitudId") Long solicitudId);
}