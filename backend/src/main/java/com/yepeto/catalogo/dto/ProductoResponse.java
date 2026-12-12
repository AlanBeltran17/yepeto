package com.yepeto.catalogo.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductoResponse(
        Long id,
        String nombre,
        String descripcion,
        Long categoriaId,
        String categoria,
        String medidasReferencia,
        String coloresDisponibles,
        String acabado,
        String materiales,
        BigDecimal precioReferencial,
        String fotoPrincipal,
        List<String> fotos
) {}