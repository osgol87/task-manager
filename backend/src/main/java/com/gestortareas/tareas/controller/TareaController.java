package com.gestortareas.tareas.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.gestortareas.tareas.dto.EstadoRequest;
import com.gestortareas.tareas.dto.TareaRequest;
import com.gestortareas.tareas.model.Estado;
import com.gestortareas.tareas.model.Prioridad;
import com.gestortareas.tareas.model.Tarea;
import com.gestortareas.tareas.service.TareaService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tareas")
public class TareaController {

	private final TareaService tareaService;

	public TareaController(TareaService tareaService) {
		this.tareaService = tareaService;
	}

	@GetMapping
	public ResponseEntity<List<Tarea>> listar(
			@RequestParam(required = false) Estado estado,
			@RequestParam(required = false) Prioridad prioridad,
			@RequestParam(name = "q", required = false) String texto,
			@RequestParam(required = false) String orden) {
		return ResponseEntity.ok(tareaService.listar(estado, prioridad, texto, orden));
	}

	@GetMapping("/{id}")
	public ResponseEntity<Tarea> obtenerPorId(@PathVariable Long id) {
		return ResponseEntity.ok(tareaService.obtenerPorId(id));
	}

	@PostMapping
	public ResponseEntity<Tarea> crear(@Valid @RequestBody TareaRequest solicitud) {
		Tarea tarea = tareaService.crear(solicitud);
		URI ubicacion = URI.create("/api/tareas/" + tarea.getId());
		return ResponseEntity.created(ubicacion).body(tarea);
	}

	@PutMapping("/{id}")
	public ResponseEntity<Tarea> actualizar(
			@PathVariable Long id,
			@Valid @RequestBody TareaRequest solicitud) {
		return ResponseEntity.ok(tareaService.actualizar(id, solicitud));
	}

	@PatchMapping("/{id}/estado")
	public ResponseEntity<Tarea> cambiarEstado(
			@PathVariable Long id,
			@Valid @RequestBody EstadoRequest solicitud) {
		return ResponseEntity.ok(tareaService.cambiarEstado(id, solicitud.getEstado()));
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> eliminar(@PathVariable Long id) {
		tareaService.eliminar(id);
		return ResponseEntity.noContent().build();
	}
}
