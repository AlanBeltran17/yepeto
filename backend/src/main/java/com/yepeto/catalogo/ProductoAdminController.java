package com.yepeto.catalogo;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.yepeto.catalogo.dto.AdminDtos.*;
import com.yepeto.catalogo.dto.AdminDtos.CategoriaRequest;
import com.yepeto.catalogo.dto.AdminDtos.DisponibleRequest;
import com.yepeto.catalogo.dto.AdminDtos.ProductoAdmin;
import com.yepeto.catalogo.dto.AdminDtos.ProductoRequest;
import com.yepeto.catalogo.dto.CategoriaResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/panel")
@RequiredArgsConstructor
public class ProductoAdminController {

    private final ProductoAdminService service;

    @GetMapping("/productos")
    public List<ProductoAdmin> listar(@RequestParam(required = false) String q,
                                      @RequestParam(required = false) Long categoriaId,
                                      @RequestParam(required = false) Boolean disponible) {
        return service.listar(q, categoriaId, disponible);
    }

    @GetMapping("/productos/{id}")
    public ProductoAdmin obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping("/productos")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoAdmin crear(@Valid @RequestBody ProductoRequest req) {
        return service.crear(req);
    }

    @PutMapping("/productos/{id}")
    public ProductoAdmin actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequest req) {
        return service.actualizar(id, req);
    }

    @PutMapping("/productos/{id}/disponible")
    public ProductoAdmin disponible(@PathVariable Long id, @Valid @RequestBody DisponibleRequest req) {
        return service.cambiarDisponible(id, req.disponible());
    }

    @PostMapping(value = "/productos/{id}/fotos", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductoAdmin subirFoto(@PathVariable Long id,
                                   @RequestParam("archivo") MultipartFile archivo) {
        return service.subirFoto(id, archivo);
    }

    @PutMapping("/productos/{id}/fotos/{fotoId}/principal")
    public ProductoAdmin principal(@PathVariable Long id, @PathVariable Long fotoId) {
        return service.marcarPrincipal(id, fotoId);
    }

    @DeleteMapping("/productos/{id}/fotos/{fotoId}")
    public ProductoAdmin eliminarFoto(@PathVariable Long id, @PathVariable Long fotoId) {
        return service.eliminarFoto(id, fotoId);
    }

    @PostMapping("/categorias")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoriaResponse crearCategoria(@Valid @RequestBody CategoriaRequest req) {
        return service.crearCategoria(req);
    }
}