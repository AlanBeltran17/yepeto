package com.yepeto.solicitud.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.yepeto.solicitud.EstadoTrabajo;

public record SeguimientoResponse(
        String codigo,
        EstadoTrabajo estado,
        String mueble,
        LocalDateTime fechaRegistro,
        List<Cambio> historial
) {
    public record Cambio(LocalDateTime fecha, EstadoTrabajo estado, String observacion) {}
}