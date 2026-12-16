package com.yepeto.catalogo;

import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.yepeto.catalogo.dto.AdminDtos.*;
import com.yepeto.catalogo.dto.AdminDtos.CategoriaRequest;
import com.yepeto.catalogo.dto.AdminDtos.FotoDto;
import com.yepeto.catalogo.dto.AdminDtos.ProductoAdmin;
import com.yepeto.catalogo.dto.AdminDtos.ProductoRequest;
import com.yepeto.catalogo.dto.CategoriaResponse;
import com.yepeto.common.FileStorageService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductoAdminService {

    private static final int MAX_FOTOS = 8;

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;
    private final FileStorageService storage;

    @Transactional(readOnly = true)
    public List<ProductoAdmin> listar(String q, Long categoriaId, Boolean disponible) {
        String f = (q == null) ? "" : q.trim().toLowerCase();
        return productoRepository.findAllByOrderByNombreAsc().stream()
                .filter(p -> categoriaId == null || p.getCategoria().getId().equals(categoriaId))
                .filter(p -> disponible == null || p.isDisponible() == disponible)
                .filter(p -> f.isEmpty() || p.getNombre().toLowerCase().contains(f))
                .map(this::toAdmin)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductoAdmin obtener(Long id) {
        return toAdmin(buscar(id));
    }

    @Transactional
    public ProductoAdmin crear(ProductoRequest req) {
        Producto p = new Producto();
        aplicar(p, req);
        p.setDisponible(req.disponible() == null || req.disponible());
        return toAdmin(productoRepository.save(p));
    }

    @Transactional
    public ProductoAdmin actualizar(Long id, ProductoRequest req) {
        Producto p = buscar(id);
        aplicar(p, req);
        return toAdmin(productoRepository.save(p));
    }

    @Transactional
    public ProductoAdmin cambiarDisponible(Long id, boolean disponible) {
        Producto p = buscar(id);
        p.setDisponible(disponible);
        return toAdmin(productoRepository.save(p));
    }

    @Transactional
    public ProductoAdmin subirFoto(Long id, MultipartFile archivo) {
        Producto p = buscar(id);
        if (p.getFotos().size() >= MAX_FOTOS) {
            throw error("Máximo " + MAX_FOTOS + " fotografías por producto");
        }
        String ruta = storage.guardarImagen(archivo, "productos");

        FotoProducto f = new FotoProducto();
        f.setProducto(p);
        f.setRuta(ruta);
        f.setOrden(p.getFotos().size());
        f.setEsPrincipal(p.getFotos().isEmpty());
        p.getFotos().add(f);
        productoRepository.saveAndFlush(p);
        return toAdmin(p);
    }

    @Transactional
    public ProductoAdmin marcarPrincipal(Long id, Long fotoId) {
        Producto p = buscar(id);
        FotoProducto elegida = buscarFoto(p, fotoId);
        p.getFotos().forEach(f -> f.setEsPrincipal(f == elegida));
        return toAdmin(p);
    }

    @Transactional
    public ProductoAdmin eliminarFoto(Long id, Long fotoId) {
        Producto p = buscar(id);
        FotoProducto f = buscarFoto(p, fotoId);
        boolean eraPrincipal = f.isEsPrincipal();
        p.getFotos().remove(f);
        if (eraPrincipal && !p.getFotos().isEmpty()) {
            p.getFotos().get(0).setEsPrincipal(true);
        }
        storage.borrar(f.getRuta());
        return toAdmin(p);
    }

    @Transactional
    public CategoriaResponse crearCategoria(CategoriaRequest req) {
        String nombre = req.nombre().trim();
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw error("Ya existe una categoría con ese nombre");
        }
        Categoria c = new Categoria();
        c.setNombre(nombre);
        c.setDescripcion(req.descripcion());
        c = categoriaRepository.save(c);
        return new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion());
    }

    // ---------- auxiliares ----------
    private void aplicar(Producto p, ProductoRequest req) {
        p.setNombre(req.nombre().trim());
        p.setDescripcion(req.descripcion());
        p.setCategoria(categoriaRepository.findById(req.categoriaId())
                .orElseThrow(() -> error("Categoría no válida")));
        p.setMedidasReferencia(req.medidasReferencia());
        p.setColoresDisponibles(req.coloresDisponibles());
        p.setAcabado(req.acabado());
        p.setMateriales(req.materiales());
        p.setPrecioReferencial(req.precioReferencial());
    }

    private Producto buscar(Long id) {
        return productoRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    private FotoProducto buscarFoto(Producto p, Long fotoId) {
        return p.getFotos().stream()
                .filter(f -> f.getId().equals(fotoId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Foto no encontrada"));
    }

    private ResponseStatusException error(String msg) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, msg);
    }

    private ProductoAdmin toAdmin(Producto p) {
        List<FotoDto> fotos = p.getFotos().stream()
                .sorted(Comparator.comparingInt((FotoProducto f) -> f.getOrden() == null ? 0 : f.getOrden()))
                .map(f -> new FotoDto(f.getId(), f.getRuta(), f.isEsPrincipal()))
                .toList();
        String principal = fotos.stream()
                .filter(FotoDto::esPrincipal)
                .map(FotoDto::ruta)
                .findFirst()
                .orElse(fotos.isEmpty() ? null : fotos.get(0).ruta());
        return new ProductoAdmin(p.getId(), p.getNombre(), p.getDescripcion(),
                p.getCategoria().getId(), p.getCategoria().getNombre(),
                p.getMedidasReferencia(), p.getColoresDisponibles(), p.getAcabado(),
                p.getMateriales(), p.getPrecioReferencial(), p.isDisponible(),
                principal, fotos);
    }
}