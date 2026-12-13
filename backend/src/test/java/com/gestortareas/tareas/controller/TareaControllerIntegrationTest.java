package com.gestortareas.tareas.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.gestortareas.tareas.model.Estado;
import com.gestortareas.tareas.model.Prioridad;
import com.gestortareas.tareas.model.Tarea;
import com.gestortareas.tareas.repository.TareaRepository;

import jakarta.persistence.EntityManager;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TareaControllerIntegrationTest {

	private static final String ORIGIN = "http://localhost:5173";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private TareaRepository tareaRepository;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private EntityManager entityManager;

	@BeforeEach
	void limpiarTabla() {
		jdbcTemplate.update("DELETE FROM tareas");
	}

	@Test
	void postValidoDebeCrearTareaConValoresPorDefecto() throws Exception {
		// Preparar
		String cuerpo = solicitudJson(
				"Nueva tarea",
				"Descripción",
				null,
				null,
				LocalDate.now().plusDays(1));

		// Ejecutar y comprobar
		mockMvc.perform(post("/api/tareas")
						.contentType(MediaType.APPLICATION_JSON)
						.content(cuerpo))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.titulo", is("Nueva tarea")))
				.andExpect(jsonPath("$.estado", is("PENDIENTE")))
				.andExpect(jsonPath("$.prioridad", is("MEDIA")));
	}

	@Test
	void postInvalidoDebeIdentificarTituloVacio() throws Exception {
		// Preparar
		String cuerpo = solicitudJson(
				"",
				null,
				null,
				null,
				LocalDate.now());

		// Ejecutar y comprobar
		mockMvc.perform(post("/api/tareas")
						.contentType(MediaType.APPLICATION_JSON)
						.content(cuerpo))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje", is("Los datos enviados no son válidos")))
				.andExpect(jsonPath("$.errores.titulo", is("El título es obligatorio")));
	}

	@Test
	void postInvalidoDebeIdentificarTituloDeCientoUnCaracteres() throws Exception {
		// Preparar
		String cuerpo = solicitudJson(
				"A".repeat(101),
				null,
				null,
				null,
				LocalDate.now());

		// Ejecutar y comprobar
		mockMvc.perform(post("/api/tareas")
						.contentType(MediaType.APPLICATION_JSON)
						.content(cuerpo))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje", is("Los datos enviados no son válidos")))
				.andExpect(jsonPath("$.errores.titulo",
						is("El título no puede superar 100 caracteres")));
	}

	@Test
	void postInvalidoDebeIdentificarFechaLimitePasada() throws Exception {
		// Preparar
		String cuerpo = solicitudJson(
				"Tarea",
				null,
				null,
				null,
				LocalDate.now().minusDays(1));

		// Ejecutar y comprobar
		mockMvc.perform(post("/api/tareas")
						.contentType(MediaType.APPLICATION_JSON)
						.content(cuerpo))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje", containsString("fecha límite")));
	}

	@Test
	void getListadoDebeDevolverListaVacia() throws Exception {
		// Ejecutar y comprobar
		mockMvc.perform(get("/api/tareas"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void getListadoDebeDevolverVariasTareas() throws Exception {
		// Preparar
		guardar("Primera", null, Estado.PENDIENTE, Prioridad.MEDIA, null);
		guardar("Segunda", null, Estado.EN_PROGRESO, Prioridad.ALTA, null);
		guardar("Tercera", null, Estado.COMPLETADA, Prioridad.BAJA, null);

		// Ejecutar y comprobar
		mockMvc.perform(get("/api/tareas"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(3)));
	}

	@Test
	void getListadoDebeAplicarCadaFiltroYLosFiltrosCombinados() throws Exception {
		// Preparar
		guardar("Pendiente media", null, Estado.PENDIENTE, Prioridad.MEDIA, null);
		guardar("Pendiente alta", null, Estado.PENDIENTE, Prioridad.ALTA, null);
		guardar("Completada media", null, Estado.COMPLETADA, Prioridad.MEDIA, null);

		// Ejecutar y comprobar
		mockMvc.perform(get("/api/tareas").param("estado", "PENDIENTE"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)));
		mockMvc.perform(get("/api/tareas").param("prioridad", "ALTA"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].titulo", is("Pendiente alta")));
		mockMvc.perform(get("/api/tareas")
						.param("estado", "PENDIENTE")
						.param("prioridad", "ALTA"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].titulo", is("Pendiente alta")));
		mockMvc.perform(get("/api/tareas")
						.param("estado", "COMPLETADA")
						.param("prioridad", "ALTA"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void getListadoDebeBuscarTextoSinDistinguirMayusculas() throws Exception {
		// Preparar
		guardar(
				"Preparar presentación",
				"Informe anual",
				Estado.PENDIENTE,
				Prioridad.MEDIA,
				null);
		guardar(
				"Revisar código",
				"Documentación técnica",
				Estado.PENDIENTE,
				Prioridad.MEDIA,
				null);

		// Ejecutar y comprobar
		mockMvc.perform(get("/api/tareas").param("q", "PREPAR"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].titulo", is("Preparar presentación")));
		mockMvc.perform(get("/api/tareas").param("q", "infor"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(1)))
				.andExpect(jsonPath("$[0].titulo", is("Preparar presentación")));
		mockMvc.perform(get("/api/tareas").param("q", "ausente"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(0)));
	}

	@Test
	void getListadoDebeAplicarTodasLasOpcionesDeOrden() throws Exception {
		// Preparar
		LocalDateTime ahora = LocalDateTime.now();
		Tarea zeta = guardar(
				"Zeta",
				null,
				Estado.PENDIENTE,
				Prioridad.MEDIA,
				LocalDate.now().plusDays(2));
		Tarea alfa = guardar(
				"Alfa",
				null,
				Estado.PENDIENTE,
				Prioridad.MEDIA,
				null);
		Tarea beta = guardar(
				"Beta",
				null,
				Estado.PENDIENTE,
				Prioridad.MEDIA,
				LocalDate.now().plusDays(1));
		actualizarFechas(
				zeta,
				ahora.minusDays(3),
				ahora.minusDays(1));
		actualizarFechas(
				alfa,
				ahora.minusDays(1),
				ahora.minusDays(3));
		actualizarFechas(
				beta,
				ahora.minusDays(2),
				ahora.minusDays(2));
		entityManager.clear();

		// Ejecutar y comprobar
		mockMvc.perform(get("/api/tareas").param("orden", "titulo"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].titulo", is("Alfa")))
				.andExpect(jsonPath("$[1].titulo", is("Beta")))
				.andExpect(jsonPath("$[2].titulo", is("Zeta")));
		mockMvc.perform(get("/api/tareas").param("orden", "fechaLimite"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].titulo", is("Beta")))
				.andExpect(jsonPath("$[1].titulo", is("Zeta")))
				.andExpect(jsonPath("$[2].titulo", is("Alfa")));
		mockMvc.perform(get("/api/tareas").param("orden", "fechaActualizacion"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].titulo", is("Zeta")))
				.andExpect(jsonPath("$[1].titulo", is("Beta")))
				.andExpect(jsonPath("$[2].titulo", is("Alfa")));
		mockMvc.perform(get("/api/tareas"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].titulo", is("Alfa")))
				.andExpect(jsonPath("$[1].titulo", is("Beta")))
				.andExpect(jsonPath("$[2].titulo", is("Zeta")));
		mockMvc.perform(get("/api/tareas").param("orden", "desconocido"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].titulo", is("Alfa")))
				.andExpect(jsonPath("$[1].titulo", is("Beta")))
				.andExpect(jsonPath("$[2].titulo", is("Zeta")));
	}

	@Test
	void getPorIdDebeDevolverTareaExistente() throws Exception {
		// Preparar
		Tarea tarea = guardar(
				"Tarea existente",
				null,
				Estado.PENDIENTE,
				Prioridad.MEDIA,
				null);

		// Ejecutar y comprobar
		mockMvc.perform(get("/api/tareas/{id}", tarea.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id", is(tarea.getId().intValue())))
				.andExpect(jsonPath("$.titulo", is("Tarea existente")));
	}

	@Test
	void getPorIdDebeDevolverErrorJsonCuandoNoExiste() throws Exception {
		// Ejecutar y comprobar
		mockMvc.perform(get("/api/tareas/{id}", 999L))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.mensaje",
						is("No se encontró la tarea con id 999")));
	}

	@Test
	void putDebeActualizarCamposYFechaActualizacion() throws Exception {
		// Preparar
		Tarea tarea = guardar(
				"Tarea original",
				"Descripción original",
				Estado.PENDIENTE,
				Prioridad.MEDIA,
				LocalDate.now().plusDays(1));
		actualizarFechas(
				tarea,
				LocalDateTime.of(2000, 1, 1, 0, 0),
				LocalDateTime.of(2000, 1, 1, 0, 0));
		entityManager.clear();
		String cuerpo = solicitudJson(
				"Tarea actualizada",
				"Descripción actualizada",
				"COMPLETADA",
				"BAJA",
				LocalDate.now().plusDays(2));

		// Ejecutar
		mockMvc.perform(put("/api/tareas/{id}", tarea.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content(cuerpo))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.titulo", is("Tarea actualizada")))
				.andExpect(jsonPath("$.descripcion", is("Descripción actualizada")))
				.andExpect(jsonPath("$.estado", is("COMPLETADA")))
				.andExpect(jsonPath("$.prioridad", is("BAJA")))
				.andExpect(jsonPath("$.fechaLimite",
						is(LocalDate.now().plusDays(2).toString())));

		// Comprobar
		Tarea actualizada = tareaRepository.findById(tarea.getId()).orElseThrow();
		assertTrue(actualizada.getFechaActualizacion()
				.isAfter(LocalDateTime.of(2000, 1, 1, 0, 0)));
	}

	@Test
	void putDebeDevolver404CuandoNoExiste() throws Exception {
		// Preparar
		String cuerpo = solicitudJson(
				"Tarea",
				null,
				null,
				null,
				LocalDate.now());

		// Ejecutar y comprobar
		mockMvc.perform(put("/api/tareas/{id}", 999L)
						.contentType(MediaType.APPLICATION_JSON)
						.content(cuerpo))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.mensaje",
						is("No se encontró la tarea con id 999")));
	}

	@Test
	void putDebeDevolver400CuandoLosDatosNoSonValidos() throws Exception {
		// Preparar
		Tarea tarea = guardar(
				"Tarea",
				null,
				Estado.PENDIENTE,
				Prioridad.MEDIA,
				LocalDate.now().plusDays(1));
		String tituloInvalido = solicitudJson(
				"",
				null,
				null,
				null,
				LocalDate.now());
		String fechaInvalida = solicitudJson(
				"Tarea",
				null,
				null,
				null,
				LocalDate.now().minusDays(1));

		// Ejecutar y comprobar
		mockMvc.perform(put("/api/tareas/{id}", tarea.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content(tituloInvalido))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errores.titulo", is("El título es obligatorio")));
		mockMvc.perform(put("/api/tareas/{id}", tarea.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content(fechaInvalida))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje", containsString("fecha límite")));
	}

	@Test
	void patchDebeAceptarCadaEstado() throws Exception {
		// Preparar
		Tarea tarea = guardar(
				"Tarea",
				null,
				Estado.PENDIENTE,
				Prioridad.MEDIA,
				null);

		// Ejecutar y comprobar
		mockMvc.perform(patch("/api/tareas/{id}/estado", tarea.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"estado\":\"EN_PROGRESO\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado", is("EN_PROGRESO")));
		mockMvc.perform(patch("/api/tareas/{id}/estado", tarea.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"estado\":\"COMPLETADA\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado", is("COMPLETADA")));
		mockMvc.perform(patch("/api/tareas/{id}/estado", tarea.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"estado\":\"PENDIENTE\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.estado", is("PENDIENTE")));
	}

	@Test
	void patchDebeDevolver400ConEstadoInvalido() throws Exception {
		// Preparar
		Tarea tarea = guardar(
				"Tarea",
				null,
				Estado.PENDIENTE,
				Prioridad.MEDIA,
				null);

		// Ejecutar y comprobar
		mockMvc.perform(patch("/api/tareas/{id}/estado", tarea.getId())
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"estado\":\"INVALIDO\"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.mensaje",
						is("El cuerpo de la solicitud no tiene un formato JSON válido")));
	}

	@Test
	void deleteDebeEliminarYPosteriorGetDebeDevolver404() throws Exception {
		// Preparar
		Tarea tarea = guardar(
				"Tarea",
				null,
				Estado.PENDIENTE,
				Prioridad.MEDIA,
				null);

		// Ejecutar y comprobar
		mockMvc.perform(delete("/api/tareas/{id}", tarea.getId()))
				.andExpect(status().isNoContent());
		mockMvc.perform(get("/api/tareas/{id}", tarea.getId()))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.mensaje",
						is("No se encontró la tarea con id " + tarea.getId())));
	}

	@Test
	void deleteDebeDevolver404CuandoNoExiste() throws Exception {
		// Ejecutar y comprobar
		mockMvc.perform(delete("/api/tareas/{id}", 999L))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.mensaje",
						is("No se encontró la tarea con id 999")));
	}

	@Test
	void peticionesDesdeFrontendDebeRecibirCabecerasCors() throws Exception {
		// Ejecutar y comprobar
		mockMvc.perform(get("/api/tareas")
						.header(HttpHeaders.ORIGIN, ORIGIN))
				.andExpect(status().isOk())
				.andExpect(header().string(
						HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
						ORIGIN))
				.andExpect(header().string(
						HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS,
						"true"));
		mockMvc.perform(options("/api/tareas")
						.header(HttpHeaders.ORIGIN, ORIGIN)
						.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
				.andExpect(status().isOk())
				.andExpect(header().string(
						HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN,
						ORIGIN))
				.andExpect(header().string(
						HttpHeaders.ACCESS_CONTROL_ALLOW_METHODS,
						containsString("POST")));
	}

	private Tarea guardar(
			String titulo,
			String descripcion,
			Estado estado,
			Prioridad prioridad,
			LocalDate fechaLimite) {
		return tareaRepository.saveAndFlush(new Tarea(
				titulo,
				descripcion,
				estado,
				prioridad,
				fechaLimite));
	}

	private void actualizarFechas(
			Tarea tarea,
			LocalDateTime fechaCreacion,
			LocalDateTime fechaActualizacion) {
		jdbcTemplate.update(
				"UPDATE tareas SET fecha_creacion = ?, fecha_actualizacion = ? WHERE id = ?",
				Timestamp.valueOf(fechaCreacion).toString(),
				Timestamp.valueOf(fechaActualizacion).toString(),
				tarea.getId());
	}

	private String solicitudJson(
			String titulo,
			String descripcion,
			String estado,
			String prioridad,
			LocalDate fechaLimite) {
		return """
				{
				  "titulo": %s,
				  "descripcion": %s,
				  "estado": %s,
				  "prioridad": %s,
				  "fechaLimite": %s
				}
				""".formatted(
				jsonString(titulo),
				jsonString(descripcion),
				jsonString(estado),
				jsonString(prioridad),
				jsonString(fechaLimite == null ? null : fechaLimite.toString()));
	}

	private String jsonString(String valor) {
		return valor == null ? "null" : "\"" + valor + "\"";
	}
}
