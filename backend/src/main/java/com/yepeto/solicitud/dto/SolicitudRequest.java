package com.yepeto.solicitud.dto;

import jakarta.validation.constraints.NotBlank;

public record SolicitudRequest(
        @NotBlank String nombre,
        @NotBlank String telefono,
        String correo,
        String direccion,
        Long productoId,
        String medidasAproximadas,
        String color,
        String distribucion,
        Integer cantidadCompartimentos,
        String tipoPuertas,
        String accesorios,
        String acabado,
        String observaciones
) {}