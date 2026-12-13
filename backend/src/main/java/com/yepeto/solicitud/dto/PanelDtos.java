package com.yepeto.solicitud.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.yepeto.cotizacion.EstadoCotizacion;
import com.yepeto.solicitud.EstadoTrabajo;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public final class PanelDtos {
    private PanelDtos() {}

    public record Resumen(Long id, String codigo, String cliente, String telefono,
                          String mueble, LocalDateTime fecha, EstadoTrabajo estado) {}

    public record CotizacionDto(Long id, LocalDateTime fecha, BigDecimal monto,
                                String materialesDefinidos, LocalDate fechaEstimadaEntrega,
                                EstadoCotizacion estado, String elaboradaPor) {}

    public record Cambio(LocalDateTime fecha, EstadoTrabajo estado,
                         String observacion, String por) {}

    public record Detalle(Long id, String codigo, EstadoTrabajo estado, String tipo,
                          LocalDateTime fechaRegistro,
                          String clienteNombre, String clienteTelefono,
                          String clienteCorreo, String clienteDireccion,
                          String mueble, String medidasAproximadas, String color,
                          String distribucion, Integer cantidadCompartimentos,
                          String tipoPuertas, String accesorios, String acabado,
                          String observaciones,
                          List<CotizacionDto> cotizaciones, List<Cambio> historial) {}

    public record CotizacionRequest(@NotNull @Positive BigDecimal monto,
                                    String materialesDefinidos,
                                    LocalDate fechaEstimadaEntrega) {}

    public record EstadoRequest(@NotNull EstadoTrabajo estado, String observacion,
                                Boolean requiereInstalacion) {}
}