package com.yepeto.trabajador;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.yepeto.trabajador.TrabajadorDtos.*;
import com.yepeto.trabajador.TrabajadorDtos.RolDto;
import com.yepeto.trabajador.TrabajadorDtos.TrabajadorDto;
import com.yepeto.trabajador.TrabajadorDtos.TrabajadorRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TrabajadorService {

    private final TrabajadorRepository repo;
    private final RolRepository rolRepo;
    private final PasswordEncoder encoder;

    @Transactional(readOnly = true)
    public List<TrabajadorDto> listar(String q) {
        String f = (q == null) ? "" : q.trim().toLowerCase();
        return repo.findAll(Sort.by("nombre")).stream()
                .filter(t -> f.isEmpty()
                        || t.getNombre().toLowerCase().contains(f)
                        || t.getUsername().toLowerCase().contains(f)
                        || t.getCi().toLowerCase().contains(f))
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RolDto> roles() {
        return rolRepo.findAll(Sort.by("id")).stream()
                .map(r -> new RolDto(r.getId(), r.getNombre()))
                .toList();
    }

    @Transactional
    public TrabajadorDto crear(TrabajadorRequest req) {
        if (req.password() == null || req.password().length() < 6) {
            throw error("La contraseña debe tener al menos 6 caracteres");
        }
        String username = req.username().trim();
        String ci = req.ci().trim();
        if (repo.findByUsername(username).isPresent()) {
            throw error("Ya existe un trabajador con ese usuario");
        }
        if (repo.findByCi(ci).isPresent()) {
            throw error("Ya existe un trabajador con ese CI");
        }
        Trabajador t = new Trabajador();
        t.setUsername(username);
        t.setPasswordHash(encoder.encode(req.password()));
        aplicar(t, req);
        return toDto(repo.save(t));
    }

    @Transactional
    public TrabajadorDto actualizar(Long id, TrabajadorRequest req, String actual) {
        Trabajador t = buscar(id);
        String ci = req.ci().trim();
        repo.findByCi(ci).filter(o -> !o.getId().equals(id)).ifPresent(o -> {
            throw error("Ya existe un trabajador con ese CI");
        });
        if (t.getUsername().equals(actual) && !t.getRol().getId().equals(req.rolId())) {
            throw error("No puedes cambiar tu propio rol");
        }
        if (req.password() != null && !req.password().isBlank()) {
            if (req.password().length() < 6) {
                throw error("La contraseña debe tener al menos 6 caracteres");
            }
            t.setPasswordHash(encoder.encode(req.password()));
        }
        aplicar(t, req); // el usuario (username) no se modifica
        return toDto(repo.save(t));
    }

    @Transactional
    public TrabajadorDto cambiarActivo(Long id, boolean activo, String actual) {
        Trabajador t = buscar(id);
        if (!activo && t.getUsername().equals(actual)) {
            throw error("No puedes dar de baja tu propio usuario");
        }
        t.setActivo(activo);
        return toDto(repo.save(t));
    }

    // ---------- auxiliares ----------
    private void aplicar(Trabajador t, TrabajadorRequest req) {
        t.setNombre(req.nombre().trim());
        t.setCi(req.ci().trim());
        t.setTelefono(req.telefono());
        t.setCorreo(req.correo());
        t.setRol(rolRepo.findById(req.rolId()).orElseThrow(() -> error("Rol no válido")));
    }

    private Trabajador buscar(Long id) {
        return repo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Trabajador no encontrado"));
    }

    private ResponseStatusException error(String msg) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
    }

    private TrabajadorDto toDto(Trabajador t) {
        return new TrabajadorDto(t.getId(), t.getNombre(), t.getCi(), t.getTelefono(),
                t.getCorreo(), t.getUsername(), t.getRol().getId(), t.getRol().getNombre(),
                t.isActivo());
    }
}