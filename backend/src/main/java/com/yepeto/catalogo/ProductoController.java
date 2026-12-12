package com.yepeto.catalogo;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.yepeto.catalogo.dto.CategoriaResponse;
import com.yepeto.catalogo.dto.ProductoResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService service;

    @GetMapping("/productos")
    public List<ProductoResponse> listar(
            @RequestParam(required = false) Long categoriaId,
            @RequestParam(required = false) String q) {
        return service.listar(categoriaId, q);
    }

    @GetMapping("/productos/{id}")
    public ProductoResponse obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @GetMapping("/categorias")
    public List<CategoriaResponse> categorias() {
        return service.categorias();
    }
}