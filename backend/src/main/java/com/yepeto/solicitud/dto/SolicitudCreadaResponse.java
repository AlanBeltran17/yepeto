package com.yepeto.solicitud.dto;

import com.yepeto.solicitud.EstadoTrabajo;

public record SolicitudCreadaResponse(String codigo, EstadoTrabajo estado) {}