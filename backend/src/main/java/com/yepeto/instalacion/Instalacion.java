package com.yepeto.instalacion;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.yepeto.pedido.Pedido;
import com.yepeto.trabajador.Trabajador;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "instalacion")
@Getter @Setter
public class Instalacion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id")
    private Pedido pedido;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trabajador_id")
    private Trabajador trabajador;

    @Column(name = "fecha_programada")
    private LocalDate fechaProgramada;

    @Column(length = 30)
    private String horario;

    @Column(length = 255)
    private String direccion;

    @Column(name = "fecha_realizada")
    private LocalDateTime fechaRealizada;

    @Column(name = "conformidad_cliente")
    private Boolean conformidadCliente = false;

    @Column(columnDefinition = "text")
    private String observaciones;
}