package com.gestortareas.tareas.dto;

import com.gestortareas.tareas.model.Estado;

import jakarta.validation.constraints.NotNull;

public class EstadoRequest {

	@NotNull(message = "El estado es obligatorio")
	private Estado estado;

	public EstadoRequest() {
	}

	public EstadoRequest(Estado estado) {
		this.estado = estado;
	}

	public Estado getEstado() {
		return estado;
	}

	public void setEstado(Estado estado) {
		this.estado = estado;
	}
}
