package com.yepeto.cliente;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.yepeto.cliente.ClienteDtos.*;
import com.yepeto.cliente.ClienteDtos.ClienteDetalle;
import com.yepeto.cliente.ClienteDtos.ClienteRequest;
import com.yepeto.cliente.ClienteDtos.ClienteResumen;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/panel/clientes")
@RequiredArgsConstructor
public class ClienteController {

    private final ClienteService service;

    @GetMapping
    public List<ClienteResumen> listar(@RequestParam(required = false) String q) {
        return service.listar(q);
    }

    @GetMapping("/{id}")
    public ClienteDetalle detalle(@PathVariable Long id) {
        return service.detalle(id);
    }

    @PutMapping("/{id}")
    public ClienteDetalle actualizar(@PathVariable Long id, @Valid @RequestBody ClienteRequest req) {
        return service.actualizar(id, req);
    }
}