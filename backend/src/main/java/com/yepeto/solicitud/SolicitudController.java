package com.yepeto.solicitud;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.yepeto.solicitud.dto.SeguimientoResponse;
import com.yepeto.solicitud.dto.SolicitudCreadaResponse;
import com.yepeto.solicitud.dto.SolicitudRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/solicitudes")
@RequiredArgsConstructor
public class SolicitudController {

    private final SolicitudService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitudCreadaResponse crear(@Valid @RequestBody SolicitudRequest request) {
        return service.crear(request);
    }

    @GetMapping("/seguimiento/{codigo}")
    public SeguimientoResponse seguimiento(@PathVariable String codigo) {
        return service.seguimiento(codigo);
    }
}