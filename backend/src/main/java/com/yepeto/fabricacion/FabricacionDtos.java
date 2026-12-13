package com.yepeto.fabricacion;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.yepeto.solicitud.EstadoTrabajo;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public final class FabricacionDtos {
    private FabricacionDtos() {}

    public record PedidoResumen(Long pedidoId, String codigo, String mueble,
                                LocalDate fechaLimite, EstadoTrabajo estado, Integer avance) {}

    public record AvanceDto(LocalDateTime fecha, String etapa, Integer porcentaje,
                            String observaciones, String por) {}

    public record Ficha(Long pedidoId, String codigo, String mueble, LocalDate fechaLimite,
                        EstadoTrabajo estado, String medidas, String color, String acabado,
                        String distribucion, Integer compartimentos, String tipoPuertas,
                        String accesorios, String observaciones, String materiales,
                        String etapaActual, Integer porcentaje, List<AvanceDto> avances) {}

    public record AvanceRequest(@NotBlank String etapa,
                                @NotNull @Min(0) @Max(100) Integer porcentaje,
                                String observaciones) {}
}