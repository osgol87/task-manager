package com.gestortareas.tareas.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.UncategorizedSQLException;
import org.springframework.test.context.ActiveProfiles;

import com.gestortareas.tareas.model.Estado;
import com.gestortareas.tareas.model.Prioridad;
import com.gestortareas.tareas.model.Tarea;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class TareaRepositoryTest {

	@Autowired
	private TareaRepository tareaRepository;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@BeforeEach
	void limpiarTabla() {
		jdbcTemplate.update("DELETE FROM tareas");
	}

	@Test
	void guardarDebeConservarTodosLosCampos() {
		// Preparar
		LocalDate fechaLimite = LocalDate.of(2030, 6, 15);
		Tarea tarea = nuevaTarea(
				"Preparar presentación",
				"Revisar los resultados",
				Estado.EN_PROGRESO,
				Prioridad.ALTA,
				fechaLimite);

		// Ejecutar
		Tarea guardada = tareaRepository.saveAndFlush(tarea);
		Tarea recuperada = tareaRepository.findById(guardada.getId()).orElseThrow();

		// Comprobar
		assertNotNull(recuperada.getId());
		assertEquals("Preparar presentación", recuperada.getTitulo());
		assertEquals("Revisar los resultados", recuperada.getDescripcion());
		assertEquals(Estado.EN_PROGRESO, recuperada.getEstado());
		assertEquals(Prioridad.ALTA, recuperada.getPrioridad());
		assertEquals(fechaLimite, recuperada.getFechaLimite());
		assertNotNull(recuperada.getFechaCreacion());
		assertNotNull(recuperada.getFechaActualizacion());
		assertEquals(recuperada.getFechaCreacion(), recuperada.getFechaActualizacion());
	}

	@Test
	void filtrosDebeEncontrarPorEstadoPrioridadYAmbos() {
		// Preparar
		Tarea pendienteMedia = nuevaTarea(
				"Pendiente media",
				null,
				Estado.PENDIENTE,
				Prioridad.MEDIA,
				null);
		Tarea pendienteAlta = nuevaTarea(
				"Pendiente alta",
				null,
				Estado.PENDIENTE,
				Prioridad.ALTA,
				null);
		Tarea completadaMedia = nuevaTarea(
				"Completada media",
				null,
				Estado.COMPLETADA,
				Prioridad.MEDIA,
				null);
		tareaRepository.saveAllAndFlush(List.of(
				pendienteMedia,
				pendienteAlta,
				completadaMedia));

		// Ejecutar
		List<Tarea> porEstado = tareaRepository.findByEstado(Estado.PENDIENTE);
		List<Tarea> porPrioridad = tareaRepository.findByPrioridad(Prioridad.ALTA);
		List<Tarea> porAmbos = tareaRepository.findByEstadoAndPrioridad(
				Estado.PENDIENTE,
				Prioridad.ALTA);

		// Comprobar
		assertEquals(2, porEstado.size());
		assertEquals(1, porPrioridad.size());
		assertEquals(1, porAmbos.size());
		assertEquals("Pendiente alta", porAmbos.get(0).getTitulo());
		assertTrue(tareaRepository.findByEstado(Estado.EN_PROGRESO).isEmpty());
		assertTrue(tareaRepository.findByPrioridad(Prioridad.BAJA).isEmpty());
		assertTrue(tareaRepository.findByEstadoAndPrioridad(
				Estado.COMPLETADA,
				Prioridad.ALTA).isEmpty());
	}

	@Test
	void buscarPorTextoDebeIgnorarMayusculasYCoincidirParcialmente() {
		// Preparar
		tareaRepository.saveAllAndFlush(List.of(
				nuevaTarea(
						"Preparar presentación",
						"Informe anual",
						Estado.PENDIENTE,
						Prioridad.MEDIA,
						null),
				nuevaTarea(
						"Revisar código",
						"Documentación técnica",
						Estado.PENDIENTE,
						Prioridad.MEDIA,
						null)));

		// Ejecutar
		List<Tarea> porTitulo = tareaRepository.buscarPorTexto("PREPAR");
		List<Tarea> porDescripcion = tareaRepository.buscarPorTexto("infor");
		List<Tarea> sinCoincidencias = tareaRepository.buscarPorTexto("ausente");

		// Comprobar
		assertEquals(1, porTitulo.size());
		assertEquals("Preparar presentación", porTitulo.get(0).getTitulo());
		assertEquals(1, porDescripcion.size());
		assertEquals("Preparar presentación", porDescripcion.get(0).getTitulo());
		assertTrue(sinCoincidencias.isEmpty());
	}

	@Test
	void checkDebeRechazarEstadoInvalido() {
		// Preparar
		String sql = """
				INSERT INTO tareas (
				    titulo, descripcion, estado, prioridad,
				    fecha_limite, fecha_creacion, fecha_actualizacion
				) VALUES (?, ?, ?, ?, ?, ?, ?)
				""";

		// Ejecutar y comprobar
		UncategorizedSQLException excepcion = assertThrows(
				UncategorizedSQLException.class,
				() -> insertarTarea(sql, "Estado inválido", "INVALIDO", "MEDIA"));
		assertTrue(excepcion.getCause().getMessage().contains("SQLITE_CONSTRAINT_CHECK"));
	}

	@Test
	void checkDebeRechazarPrioridadInvalida() {
		// Preparar
		String sql = """
				INSERT INTO tareas (
				    titulo, descripcion, estado, prioridad,
				    fecha_limite, fecha_creacion, fecha_actualizacion
				) VALUES (?, ?, ?, ?, ?, ?, ?)
				""";

		// Ejecutar y comprobar
		UncategorizedSQLException excepcion = assertThrows(
				UncategorizedSQLException.class,
				() -> insertarTarea(sql, "Prioridad inválida", "PENDIENTE", "INVALIDO"));
		assertTrue(excepcion.getCause().getMessage().contains("SQLITE_CONSTRAINT_CHECK"));
	}

	@Test
	void checkDebeRechazarTituloVacio() {
		// Preparar
		String sql = """
				INSERT INTO tareas (
				    titulo, descripcion, estado, prioridad,
				    fecha_limite, fecha_creacion, fecha_actualizacion
				) VALUES (?, ?, ?, ?, ?, ?, ?)
				""";

		// Ejecutar y comprobar
		UncategorizedSQLException excepcion = assertThrows(
				UncategorizedSQLException.class,
				() -> insertarTarea(sql, "", "PENDIENTE", "MEDIA"));
		assertTrue(excepcion.getCause().getMessage().contains("SQLITE_CONSTRAINT_CHECK"));
	}

	@Test
	void borrarDebeEliminarLaTarea() {
		// Preparar
		Tarea tarea = tareaRepository.saveAndFlush(nuevaTarea(
				"Tarea para borrar",
				null,
				Estado.PENDIENTE,
				Prioridad.MEDIA,
				null));
		Long id = tarea.getId();

		// Ejecutar
		tareaRepository.deleteById(id);
		tareaRepository.flush();

		// Comprobar
		assertFalse(tareaRepository.findById(id).isPresent());
	}

	private void insertarTarea(
			String sql,
			String titulo,
			String estado,
			String prioridad) {
		String fecha = LocalDateTime.now().toString();
		jdbcTemplate.update(
				sql,
				titulo,
				null,
				estado,
				prioridad,
				null,
				fecha,
				fecha);
	}

	private Tarea nuevaTarea(
			String titulo,
			String descripcion,
			Estado estado,
			Prioridad prioridad,
			LocalDate fechaLimite) {
		return new Tarea(
				titulo,
				descripcion,
				estado,
				prioridad,
				fechaLimite);
	}
}
