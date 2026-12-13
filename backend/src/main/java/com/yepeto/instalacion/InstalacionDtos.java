package com.yepeto.instalacion;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.yepeto.solicitud.EstadoTrabajo;

import jakarta.validation.constraints.NotNull;

public final class InstalacionDtos {
    private InstalacionDtos() {}

    public record Resumen(Long pedidoId, String codigo, String cliente, String mueble,
                          LocalDate fechaProgramada, String horario, EstadoTrabajo estado) {}

    public record Ficha(Long pedidoId, String codigo, EstadoTrabajo estado, String mueble,
                        String clienteNombre, String clienteTelefono, String clienteDireccion,
                        LocalDate fechaProgramada, String horario, String direccionInstalacion,
                        String asignado, LocalDateTime fechaRealizada,
                        Boolean conformidadCliente, String observaciones) {}

    public record ProgramarRequest(@NotNull LocalDate fechaProgramada, String horario,
                                   String direccion) {}

    public record ConfirmarRequest(Boolean conformidadCliente, String observaciones) {}
}