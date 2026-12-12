package com.gestortareas.tareas.dto;

import java.time.LocalDate;

import com.gestortareas.tareas.model.Estado;
import com.gestortareas.tareas.model.Prioridad;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TareaRequest {

	@NotBlank(message = "El título es obligatorio")
	@Size(max = 100, message = "El título no puede superar 100 caracteres")
	private String titulo;

	private String descripcion;

	private Estado estado;

	private Prioridad prioridad;

	private LocalDate fechaLimite;

	public TareaRequest() {
	}

	public TareaRequest(String titulo, String descripcion, Estado estado, Prioridad prioridad,
			LocalDate fechaLimite) {
		this.titulo = titulo;
		this.descripcion = descripcion;
		this.estado = estado;
		this.prioridad = prioridad;
		this.fechaLimite = fechaLimite;
	}

	public String getTitulo() {
		return titulo;
	}

	public void setTitulo(String titulo) {
		this.titulo = titulo;
	}

	public String getDescripcion() {
		return descripcion;
	}

	public void setDescripcion(String descripcion) {
		this.descripcion = descripcion;
	}

	public Estado getEstado() {
		return estado;
	}

	public void setEstado(Estado estado) {
		this.estado = estado;
	}

	public Prioridad getPrioridad() {
		return prioridad;
	}

	public void setPrioridad(Prioridad prioridad) {
		this.prioridad = prioridad;
	}

	public LocalDate getFechaLimite() {
		return fechaLimite;
	}

	public void setFechaLimite(LocalDate fechaLimite) {
		this.fechaLimite = fechaLimite;
	}
}
