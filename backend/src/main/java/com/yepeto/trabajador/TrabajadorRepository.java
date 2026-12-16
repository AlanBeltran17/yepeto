package com.yepeto.trabajador;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TrabajadorRepository extends JpaRepository<Trabajador, Long> {
    Optional<Trabajador> findByUsername(String username);

    Optional<Trabajador> findByCi(String ci);
}