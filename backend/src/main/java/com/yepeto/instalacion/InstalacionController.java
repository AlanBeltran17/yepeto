package com.yepeto.instalacion;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yepeto.instalacion.InstalacionDtos.*;
import com.yepeto.instalacion.InstalacionDtos.ConfirmarRequest;
import com.yepeto.instalacion.InstalacionDtos.Ficha;
import com.yepeto.instalacion.InstalacionDtos.ProgramarRequest;
import com.yepeto.instalacion.InstalacionDtos.Resumen;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/instalacion/pedidos")
@RequiredArgsConstructor
public class InstalacionController {

    private final InstalacionService service;

    @GetMapping
    public List<Resumen> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Ficha ficha(@PathVariable Long id) {
        return service.ficha(id);
    }

    @PostMapping("/{id}/programar")
    public Ficha programar(@PathVariable Long id, @Valid @RequestBody ProgramarRequest req,
                           Authentication auth) {
        return service.programar(id, req, auth.getName());
    }

    @PostMapping("/{id}/confirmar")
    public Ficha confirmar(@PathVariable Long id, @RequestBody ConfirmarRequest req,
                           Authentication auth) {
        return service.confirmar(id, req, auth.getName());
    }
}