package com.yepeto.solicitud;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.yepeto.trabajador.Trabajador;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SolicitudEstadoService {

    private final SolicitudRepository solicitudRepository;
    private final HistorialEstadoRepository historialRepository;

    @Transactional
    public void cambiar(Solicitud s, EstadoTrabajo nuevo, String observacion, Trabajador t) {
        HistorialEstado h = new HistorialEstado();
        h.setSolicitud(s);
        h.setTrabajador(t);
        h.setEstadoAnterior(s.getEstado());
        h.setEstadoNuevo(nuevo);
        h.setObservacion(observacion);
        historialRepository.save(h);
        s.setEstado(nuevo);
        solicitudRepository.save(s);
    }
}