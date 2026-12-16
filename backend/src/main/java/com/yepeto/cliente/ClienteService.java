package com.yepeto.cliente;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.yepeto.cliente.ClienteDtos.*;
import com.yepeto.cliente.ClienteDtos.ClienteDetalle;
import com.yepeto.cliente.ClienteDtos.ClienteRequest;
import com.yepeto.cliente.ClienteDtos.ClienteResumen;
import com.yepeto.cliente.ClienteDtos.SolicitudCliente;
import com.yepeto.solicitud.SolicitudRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final SolicitudRepository solicitudRepository;

    @Transactional(readOnly = true)
    public List<ClienteResumen> listar(String q) {
        String f = (q == null) ? "" : q.trim().toLowerCase();
        Map<Long, Long> conteo = new HashMap<>();
        for (Object[] fila : solicitudRepository.contarPorCliente()) {
            conteo.put((Long) fila[0], (Long) fila[1]);
        }
        return clienteRepository.findAll(Sort.by("nombre")).stream()
                .filter(c -> f.isEmpty()
                        || c.getNombre().toLowerCase().contains(f)
                        || c.getTelefono().contains(f)
                        || (c.getCorreo() != null && c.getCorreo().toLowerCase().contains(f)))
                .map(c -> new ClienteResumen(c.getId(), c.getNombre(), c.getTelefono(),
                        c.getCorreo(), c.getDireccion(), conteo.getOrDefault(c.getId(), 0L)))
                .toList();
    }

    @Transactional(readOnly = true)
    public ClienteDetalle detalle(Long id) {
        return toDetalle(buscar(id));
    }

    @Transactional
    public ClienteDetalle actualizar(Long id, ClienteRequest req) {
        Cliente c = buscar(id);
        c.setNombre(req.nombre().trim());
        c.setTelefono(req.telefono().trim());
        c.setCorreo(req.correo());
        c.setDireccion(req.direccion());
        clienteRepository.save(c);
        return toDetalle(c);
    }

    private Cliente buscar(Long id) {
        return clienteRepository.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado"));
    }

    private ClienteDetalle toDetalle(Cliente c) {
        var solicitudes = solicitudRepository.findByClienteConProducto(c.getId()).stream()
                .map(s -> new SolicitudCliente(s.getId(), s.getCodigo(),
                        s.getProducto() != null ? s.getProducto().getNombre() : "Mueble a medida",
                        s.getFechaRegistro(), s.getEstado()))
                .toList();
        return new ClienteDetalle(c.getId(), c.getNombre(), c.getTelefono(),
                c.getCorreo(), c.getDireccion(), solicitudes);
    }
}