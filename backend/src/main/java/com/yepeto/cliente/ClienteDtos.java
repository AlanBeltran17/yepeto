package com.yepeto.cliente;

import java.time.LocalDateTime;
import java.util.List;

import com.yepeto.solicitud.EstadoTrabajo;

import jakarta.validation.constraints.NotBlank;

public final class ClienteDtos {
    private ClienteDtos() {}

    public record SolicitudCliente(Long id, String codigo, String mueble,
                                   LocalDateTime fecha, EstadoTrabajo estado) {}

    public record ClienteResumen(Long id, String nombre, String telefono, String correo,
                                 String direccion, long solicitudes) {}

    public record ClienteDetalle(Long id, String nombre, String telefono, String correo,
                                 String direccion, List<SolicitudCliente> solicitudes) {}

    public record ClienteRequest(@NotBlank String nombre, @NotBlank String telefono,
                                 String correo, String direccion) {}
}