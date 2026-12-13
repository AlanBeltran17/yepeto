package com.yepeto.solicitud;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.yepeto.solicitud.dto.PanelDtos.*;
import com.yepeto.solicitud.dto.PanelDtos.CotizacionRequest;
import com.yepeto.solicitud.dto.PanelDtos.Detalle;
import com.yepeto.solicitud.dto.PanelDtos.EstadoRequest;
import com.yepeto.solicitud.dto.PanelDtos.Resumen;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/panel/solicitudes")
@RequiredArgsConstructor
public class PanelSolicitudController {

    private final PanelSolicitudService service;

    @GetMapping
    public List<Resumen> listar(@RequestParam(required = false) EstadoTrabajo estado,
                                @RequestParam(required = false) String q) {
        return service.listar(estado, q);
    }

    @GetMapping("/{id}")
    public Detalle detalle(@PathVariable Long id) {
        return service.detalle(id);
    }

    @PostMapping("/{id}/cotizaciones")
    @ResponseStatus(HttpStatus.CREATED)
    public Detalle cotizar(@PathVariable Long id,
                           @Valid @RequestBody CotizacionRequest req,
                           Authentication auth) {
        return service.cotizar(id, req, auth.getName());
    }

    @PutMapping("/{id}/estado")
    public Detalle cambiarEstado(@PathVariable Long id,
                                 @Valid @RequestBody EstadoRequest req,
                                 Authentication auth) {
        return service.cambiarEstado(id, req, auth.getName());
    }
}