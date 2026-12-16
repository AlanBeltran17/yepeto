package com.yepeto.catalogo.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public final class AdminDtos {
    private AdminDtos() {}

    public record FotoDto(Long id, String ruta, boolean esPrincipal) {}

    public record ProductoAdmin(Long id, String nombre, String descripcion,
                                Long categoriaId, String categoria,
                                String medidasReferencia, String coloresDisponibles,
                                String acabado, String materiales,
                                BigDecimal precioReferencial, boolean disponible,
                                String fotoPrincipal, List<FotoDto> fotos) {}

    public record ProductoRequest(@NotBlank String nombre, String descripcion,
                                  @NotNull Long categoriaId,
                                  String medidasReferencia, String coloresDisponibles,
                                  String acabado, String materiales,
                                  @NotNull @PositiveOrZero BigDecimal precioReferencial,
                                  Boolean disponible) {}

    public record DisponibleRequest(@NotNull Boolean disponible) {}

    public record CategoriaRequest(@NotBlank String nombre, String descripcion) {}
}