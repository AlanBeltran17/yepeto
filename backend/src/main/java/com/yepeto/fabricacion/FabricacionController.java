package com.yepeto.fabricacion;

import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yepeto.fabricacion.FabricacionDtos.*;
import com.yepeto.fabricacion.FabricacionDtos.AvanceRequest;
import com.yepeto.fabricacion.FabricacionDtos.Ficha;
import com.yepeto.fabricacion.FabricacionDtos.PedidoResumen;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/fabricacion/pedidos")
@RequiredArgsConstructor
public class FabricacionController {

    private final FabricacionService service;

    @GetMapping
    public List<PedidoResumen> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Ficha ficha(@PathVariable Long id) {
        return service.ficha(id);
    }

    @PostMapping("/{id}/avances")
    public Ficha avance(@PathVariable Long id, @Valid @RequestBody AvanceRequest req,
                        Authentication auth) {
        return service.registrarAvance(id, req, auth.getName());
    }

    @PostMapping("/{id}/terminar")
    public Ficha terminar(@PathVariable Long id, Authentication auth) {
        return service.terminar(id, auth.getName());
    }
}