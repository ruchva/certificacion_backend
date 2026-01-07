package com.minedu.planificacion.diploma.diploma_backend.domain.models;

import java.util.UUID;

import lombok.Data;

@Data
public class ServiciosModel {
	private UUID idServicio;
	private String nombreServicio;
	private String descripcion;
}
