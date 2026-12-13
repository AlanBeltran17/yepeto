package com.yepeto.auth;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.yepeto.trabajador.Trabajador;
import com.yepeto.trabajador.TrabajadorRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    public record UsuarioResponse(String username, String nombre, String rol) {}

    private final TrabajadorRepository repo;

    @GetMapping("/me")
    public UsuarioResponse me(Authentication auth) {
        Trabajador t = repo.findByUsername(auth.getName()).orElseThrow();
        return new UsuarioResponse(t.getUsername(), t.getNombre(), t.getRol().getNombre());
    }
}