package com.gestortareas.tareas.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.gestortareas.tareas.dto.TareaRequest;
import com.gestortareas.tareas.exception.TareaNoEncontradaException;
import com.gestortareas.tareas.model.Estado;
import com.gestortareas.tareas.model.Prioridad;
import com.gestortareas.tareas.model.Tarea;
import com.gestortareas.tareas.repository.TareaRepository;

@Service
@Transactional(readOnly = true)
public class TareaService {

	private final TareaRepository tareaRepository;

	public TareaService(TareaRepository tareaRepository) {
		this.tareaRepository = tareaRepository;
	}

	public List<Tarea> listar(Estado estado, Prioridad prioridad, String texto, String orden) {
		List<Tarea> tareas = buscarTareas(estado, prioridad, texto);
		ordenar(tareas, orden);
		return tareas;
	}

	public Tarea obtenerPorId(Long id) {
		return tareaRepository.findById(id)
				.orElseThrow(() -> new TareaNoEncontradaException(id));
	}

	@Transactional
	public Tarea crear(TareaRequest solicitud) {
		validarFechaLimite(solicitud.getFechaLimite());

		Tarea tarea = new Tarea(
				solicitud.getTitulo().trim(),
				solicitud.getDescripcion(),
				solicitud.getEstado(),
				solicitud.getPrioridad(),
				solicitud.getFechaLimite());
		return tareaRepository.save(tarea);
	}

	@Transactional
	public Tarea actualizar(Long id, TareaRequest solicitud) {
		Tarea tarea = obtenerPorId(id);
		LocalDate nuevaFechaLimite = solicitud.getFechaLimite();
		if (nuevaFechaLimite != null
				&& !nuevaFechaLimite.equals(tarea.getFechaLimite())) {
			validarFechaLimite(nuevaFechaLimite);
		}

		tarea.setTitulo(solicitud.getTitulo().trim());
		tarea.setDescripcion(solicitud.getDescripcion());
		tarea.setEstado(solicitud.getEstado() != null
				? solicitud.getEstado()
				: Estado.PENDIENTE);
		tarea.setPrioridad(solicitud.getPrioridad() != null
				? solicitud.getPrioridad()
				: Prioridad.MEDIA);
		tarea.setFechaLimite(nuevaFechaLimite);
		return tareaRepository.save(tarea);
	}

	@Transactional
	public Tarea cambiarEstado(Long id, Estado estado) {
		Tarea tarea = obtenerPorId(id);
		tarea.setEstado(estado);
		return tareaRepository.save(tarea);
	}

	@Transactional
	public void eliminar(Long id) {
		Tarea tarea = obtenerPorId(id);
		tareaRepository.delete(tarea);
	}

	private List<Tarea> buscarTareas(Estado estado, Prioridad prioridad, String texto) {
		List<Tarea> tareas;

		if (texto != null && !texto.isBlank()) {
			tareas = tareaRepository.buscarPorTexto(texto.trim());
		} else if (estado != null && prioridad != null) {
			tareas = tareaRepository.findByEstadoAndPrioridad(estado, prioridad);
		} else if (estado != null) {
			tareas = tareaRepository.findByEstado(estado);
		} else if (prioridad != null) {
			tareas = tareaRepository.findByPrioridad(prioridad);
		} else {
			tareas = tareaRepository.findAll();
		}

		if (texto != null && !texto.isBlank()) {
			tareas.removeIf(tarea ->
					(estado != null && tarea.getEstado() != estado)
							|| (prioridad != null && tarea.getPrioridad() != prioridad));
		}

		return tareas;
	}

	private void ordenar(List<Tarea> tareas, String orden) {
		if (orden == null || orden.isBlank()) {
			tareas.sort(Comparator.comparing(Tarea::getFechaCreacion).reversed());
			return;
		}

		switch (orden) {
			case "titulo" -> tareas.sort(Comparator.comparing(Tarea::getTitulo));
			case "fechaLimite" -> tareas.sort(Comparator.comparing(
					Tarea::getFechaLimite,
					Comparator.nullsLast(Comparator.naturalOrder())));
			case "fechaActualizacion" -> tareas.sort(Comparator.comparing(
					Tarea::getFechaActualizacion).reversed());
			default -> tareas.sort(Comparator.comparing(Tarea::getFechaCreacion).reversed());
		}
	}

	private void validarFechaLimite(LocalDate fechaLimite) {
		if (fechaLimite != null && fechaLimite.isBefore(LocalDate.now())) {
			throw new IllegalArgumentException(
					"La fecha límite no puede ser anterior a la fecha actual");
		}
	}
}
