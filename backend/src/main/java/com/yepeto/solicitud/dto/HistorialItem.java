package com.yepeto.solicitud.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.yepeto.solicitud.EstadoTrabajo;

public record HistorialItem(Long id, String codigo, String cliente, String telefono,
                            String mueble, EstadoTrabajo estado,
                            LocalDateTime fechaRegistro, LocalDateTime fechaCierre,
                            BigDecimal monto) {}