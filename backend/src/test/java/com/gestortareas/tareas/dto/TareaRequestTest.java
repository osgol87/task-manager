package com.gestortareas.tareas.dto;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.Set;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class TareaRequestTest {

	private static ValidatorFactory factory;
	private static Validator validator;

	@BeforeAll
	static void crearValidator() {
		factory = Validation.buildDefaultValidatorFactory();
		validator = factory.getValidator();
	}

	@AfterAll
	static void cerrarValidator() {
		factory.close();
	}

	@Test
	void debeRechazarTituloNulo() {
		// Preparar
		TareaRequest solicitud = nuevaSolicitud(null, LocalDate.now());

		// Ejecutar
		Set<ConstraintViolation<TareaRequest>> violaciones = validator.validate(solicitud);

		// Comprobar
		assertTrue(violaciones.stream()
				.anyMatch(violacion -> violacion.getPropertyPath().toString().equals("titulo")));
	}

	@Test
	void debeRechazarTituloVacio() {
		// Preparar
		TareaRequest solicitud = nuevaSolicitud("", LocalDate.now());

		// Ejecutar
		Set<ConstraintViolation<TareaRequest>> violaciones = validator.validate(solicitud);

		// Comprobar
		assertTrue(violaciones.stream()
				.anyMatch(violacion -> violacion.getPropertyPath().toString().equals("titulo")));
	}

	@Test
	void debeRechazarTituloDeSoloEspacios() {
		// Preparar
		TareaRequest solicitud = nuevaSolicitud("   ", LocalDate.now());

		// Ejecutar
		Set<ConstraintViolation<TareaRequest>> violaciones = validator.validate(solicitud);

		// Comprobar
		assertTrue(violaciones.stream()
				.anyMatch(violacion -> violacion.getPropertyPath().toString().equals("titulo")));
	}

	@Test
	void debeAceptarTituloDeUnCaracter() {
		// Preparar
		TareaRequest solicitud = nuevaSolicitud("A", LocalDate.now());

		// Ejecutar
		Set<ConstraintViolation<TareaRequest>> violaciones = validator.validate(solicitud);

		// Comprobar
		assertTrue(violaciones.isEmpty());
	}

	@Test
	void debeAceptarTituloDeCienCaracteres() {
		// Preparar
		TareaRequest solicitud = nuevaSolicitud("A".repeat(100), LocalDate.now());

		// Ejecutar
		Set<ConstraintViolation<TareaRequest>> violaciones = validator.validate(solicitud);

		// Comprobar
		assertTrue(violaciones.isEmpty());
	}

	@Test
	void debeRechazarTituloDeCientoUnCaracteres() {
		// Preparar
		TareaRequest solicitud = nuevaSolicitud("A".repeat(101), LocalDate.now());

		// Ejecutar
		Set<ConstraintViolation<TareaRequest>> violaciones = validator.validate(solicitud);

		// Comprobar
		assertTrue(violaciones.stream()
				.anyMatch(violacion -> violacion.getPropertyPath().toString().equals("titulo")));
	}

	@Test
	void debeAceptarFechaLimiteDeHoy() {
		// Preparar
		TareaRequest solicitud = nuevaSolicitud("Tarea", LocalDate.now());

		// Ejecutar
		Set<ConstraintViolation<TareaRequest>> violaciones = validator.validate(solicitud);

		// Comprobar
		assertTrue(violaciones.isEmpty());
	}

	@Test
	void debeAceptarFechaLimiteDeManana() {
		// Preparar
		TareaRequest solicitud = nuevaSolicitud("Tarea", LocalDate.now().plusDays(1));

		// Ejecutar
		Set<ConstraintViolation<TareaRequest>> violaciones = validator.validate(solicitud);

		// Comprobar
		assertTrue(violaciones.isEmpty());
	}

	@Test
	void debeAceptarSolicitudCompletamenteValida() {
		// Preparar
		TareaRequest solicitud = nuevaSolicitud("Tarea válida", LocalDate.now().plusDays(1));

		// Ejecutar
		Set<ConstraintViolation<TareaRequest>> violaciones = validator.validate(solicitud);

		// Comprobar
		assertTrue(violaciones.isEmpty());
	}

	private TareaRequest nuevaSolicitud(String titulo, LocalDate fechaLimite) {
		return new TareaRequest(titulo, "Descripción", null, null, fechaLimite);
	}
}
