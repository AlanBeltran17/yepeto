package com.yepeto.catalogo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @EntityGraph(attributePaths = {"categoria", "fotos"})
    List<Producto> findByDisponibleTrue();

    @EntityGraph(attributePaths = {"categoria", "fotos"})
    List<Producto> findByDisponibleTrueAndCategoriaId(Long categoriaId);

    @EntityGraph(attributePaths = {"categoria", "fotos"})
    Optional<Producto> findByIdAndDisponibleTrue(Long id);

    @EntityGraph(attributePaths = {"categoria", "fotos"})
    List<Producto> findAllByOrderByNombreAsc();
}