package com.minedu.planificacion.diploma.certificacion_backend.infrastructure.persistence.entities;

import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "modulos", schema = "usuarios")
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = "id")
public class ModuloEntity {

    private String _transaccion;
    private Long _usuario_creacion;
    private Timestamp _fecha_creacion;
    private Long _usuario_modificacion;
    private Timestamp _fecha_modificacion;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String label;
    private String url;
    private String nombre;
    private String propiedades;

    @Column(name = "_estado", nullable = false)
    @Enumerated(EnumType.STRING) // Mapea String 'ACTIVO'/'INACTIVO'
    private EstadoEntity estado; // Usamos enum

    // --- Referencia al padre (auto-referencia) ---
    // Muchos módulos pueden tener un mismo padre, un módulo tiene solo un padre.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_modulo", referencedColumnName = "id") // Nombre para el constraint FK (puedes ajustarlo)
    @JsonBackReference
    @ToString.Exclude
    private ModuloEntity modulo; // El módulo padre

    // hijos (opcional, si necesitas acceder a los hijos desde el padre) ---
    // Un módulo padre puede tener muchos módulos hijos.
    @OneToMany(mappedBy = "modulo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JsonManagedReference
    private Set<ModuloEntity> hijos = new HashSet<>(); // Usa Set para evitar duplicados

}
