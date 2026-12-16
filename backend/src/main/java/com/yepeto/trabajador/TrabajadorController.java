package com.yepeto.trabajador;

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

import com.yepeto.trabajador.TrabajadorDtos.*;
import com.yepeto.trabajador.TrabajadorDtos.ActivoRequest;
import com.yepeto.trabajador.TrabajadorDtos.RolDto;
import com.yepeto.trabajador.TrabajadorDtos.TrabajadorDto;
import com.yepeto.trabajador.TrabajadorDtos.TrabajadorRequest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class TrabajadorController {

    private final TrabajadorService service;

    @GetMapping("/trabajadores")
    public List<TrabajadorDto> listar(@RequestParam(required = false) String q) {
        return service.listar(q);
    }

    @GetMapping("/roles")
    public List<RolDto> roles() {
        return service.roles();
    }

    @PostMapping("/trabajadores")
    @ResponseStatus(HttpStatus.CREATED)
    public TrabajadorDto crear(@Valid @RequestBody TrabajadorRequest req) {
        return service.crear(req);
    }

    @PutMapping("/trabajadores/{id}")
    public TrabajadorDto actualizar(@PathVariable Long id,
                                    @Valid @RequestBody TrabajadorRequest req,
                                    Authentication auth) {
        return service.actualizar(id, req, auth.getName());
    }

    @PutMapping("/trabajadores/{id}/activo")
    public TrabajadorDto activo(@PathVariable Long id,
                                @Valid @RequestBody ActivoRequest req,
                                Authentication auth) {
        return service.cambiarActivo(id, req.activo(), auth.getName());
    }
}