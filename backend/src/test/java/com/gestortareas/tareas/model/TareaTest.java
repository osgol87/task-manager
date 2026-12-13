package com.gestortareas.tareas.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class TareaTest {

	@Test
	void estaVencidaDebeSerVerdaderaConFechaLimitePasada() {
		// Preparar
		Tarea tarea = nuevaTarea(LocalDate.now().minusDays(1), Estado.PENDIENTE);

		// Ejecutar
		boolean resultado = tarea.estaVencida();

		// Comprobar
		assertTrue(resultado);
	}

	@Test
	void estaVencidaDebeSerFalsaConFechaLimiteDeHoy() {
		// Preparar
		Tarea tarea = nuevaTarea(LocalDate.now(), Estado.PENDIENTE);

		// Ejecutar
		boolean resultado = tarea.estaVencida();

		// Comprobar
		assertFalse(resultado);
	}

	@Test
	void estaVencidaDebeSerFalsaConFechaLimiteFutura() {
		// Preparar
		Tarea tarea = nuevaTarea(LocalDate.now().plusDays(1), Estado.PENDIENTE);

		// Ejecutar
		boolean resultado = tarea.estaVencida();

		// Comprobar
		assertFalse(resultado);
	}

	@Test
	void estaVencidaDebeSerFalsaSinFechaLimite() {
		// Preparar
		Tarea tarea = nuevaTarea(null, Estado.PENDIENTE);

		// Ejecutar
		boolean resultado = tarea.estaVencida();

		// Comprobar
		assertFalse(resultado);
	}

	@Test
	void estaVencidaDebeSerFalsaCuandoLaTareaEstaCompletada() {
		// Preparar
		Tarea tarea = nuevaTarea(LocalDate.now().minusDays(1), Estado.COMPLETADA);

		// Ejecutar
		boolean resultado = tarea.estaVencida();

		// Comprobar
		assertFalse(resultado);
	}

	private Tarea nuevaTarea(LocalDate fechaLimite, Estado estado) {
		return new Tarea(
				"Tarea",
				null,
				estado,
				Prioridad.MEDIA,
				fechaLimite);
	}
}
