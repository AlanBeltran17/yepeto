package com.yepeto.catalogo;

import java.util.Comparator;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.yepeto.catalogo.dto.CategoriaResponse;
import com.yepeto.catalogo.dto.ProductoResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public List<ProductoResponse> listar(Long categoriaId, String q) {
        List<Producto> productos = (categoriaId != null)
                ? productoRepository.findByDisponibleTrueAndCategoriaId(categoriaId)
                : productoRepository.findByDisponibleTrue();

        return productos.stream()
                .filter(p -> q == null || q.isBlank()
                        || p.getNombre().toLowerCase().contains(q.toLowerCase()))
                .map(this::toResponse)
                .toList();
    }

    public ProductoResponse obtener(Long id) {
        return productoRepository.findByIdAndDisponibleTrue(id)
                .map(this::toResponse)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    public List<CategoriaResponse> categorias() {
        return categoriaRepository.findAll().stream()
                .map(c -> new CategoriaResponse(c.getId(), c.getNombre(), c.getDescripcion()))
                .toList();
    }

    private ProductoResponse toResponse(Producto p) {
        List<FotoProducto> fotos = p.getFotos().stream()
                .sorted(Comparator.comparing(f -> f.getOrden() == null ? 0 : f.getOrden()))
                .toList();
        String principal = fotos.stream()
                .filter(FotoProducto::isEsPrincipal)
                .map(FotoProducto::getRuta)
                .findFirst()
                .orElse(fotos.isEmpty() ? null : fotos.get(0).getRuta());

        return new ProductoResponse(
                p.getId(), p.getNombre(), p.getDescripcion(),
                p.getCategoria().getId(), p.getCategoria().getNombre(),
                p.getMedidasReferencia(), p.getColoresDisponibles(),
                p.getAcabado(), p.getMateriales(), p.getPrecioReferencial(),
                principal,
                fotos.stream().map(FotoProducto::getRuta).toList());
    }
}