package com.gestortareas.tareas.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.gestortareas.tareas.dto.TareaRequest;
import com.gestortareas.tareas.exception.TareaNoEncontradaException;
import com.gestortareas.tareas.model.Estado;
import com.gestortareas.tareas.model.Prioridad;
import com.gestortareas.tareas.model.Tarea;
import com.gestortareas.tareas.repository.TareaRepository;

@ExtendWith(MockitoExtension.class)
class TareaServiceTest {

	@Mock
	private TareaRepository tareaRepository;

	private TareaService tareaService;

	@BeforeEach
	void configurar() {
		tareaService = new TareaService(tareaRepository);
	}

	@Test
	void crearDebeAplicarValoresPorDefecto() {
		TareaRequest solicitud = new TareaRequest(
				"  Preparar presentación  ",
				"Descripción",
				null,
				null,
				LocalDate.now());
		when(tareaRepository.save(any(Tarea.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

		Tarea tarea = tareaService.crear(solicitud);

		assertEquals("Preparar presentación", tarea.getTitulo());
		assertEquals(Estado.PENDIENTE, tarea.getEstado());
		assertEquals(Prioridad.MEDIA, tarea.getPrioridad());
		verify(tareaRepository).save(tarea);
	}

	@Test
	void crearDebeRechazarFechaLimiteAnteriorAHoy() {
		TareaRequest solicitud = new TareaRequest(
				"Tarea",
				null,
				null,
				null,
				LocalDate.now().minusDays(1));

		IllegalArgumentException excepcion = assertThrows(
				IllegalArgumentException.class,
				() -> tareaService.crear(solicitud));

		assertEquals(
				"La fecha límite no puede ser anterior a la fecha actual",
				excepcion.getMessage());
		verify(tareaRepository, never()).save(any());
	}

	@Test
	void obtenerPorIdDebeLanzarExcepcionCuandoNoExiste() {
		when(tareaRepository.findById(99L)).thenReturn(Optional.empty());

		assertThrows(
				TareaNoEncontradaException.class,
				() -> tareaService.obtenerPorId(99L));
	}

	@Test
	void cambiarEstadoDebeGuardarElNuevoEstado() {
		Tarea tarea = nuevaTarea();
		when(tareaRepository.findById(1L)).thenReturn(Optional.of(tarea));
		when(tareaRepository.save(tarea)).thenReturn(tarea);

		Tarea resultado = tareaService.cambiarEstado(1L, Estado.COMPLETADA);

		assertEquals(Estado.COMPLETADA, resultado.getEstado());
		verify(tareaRepository).save(tarea);
	}

	@Test
	void listarDebeFiltrarPorEstadoYPrioridad() {
		Tarea tarea = nuevaTarea();
		when(tareaRepository.findByEstadoAndPrioridad(
				Estado.PENDIENTE,
				Prioridad.ALTA)).thenReturn(new ArrayList<>(List.of(tarea)));

		List<Tarea> resultado = tareaService.listar(
				Estado.PENDIENTE,
				Prioridad.ALTA,
				null,
				null);

		assertEquals(List.of(tarea), resultado);
		verify(tareaRepository).findByEstadoAndPrioridad(
				Estado.PENDIENTE,
				Prioridad.ALTA);
	}

	@Test
	void listarPorTextoDebeAplicarFiltrosDeEstadoYPrioridad() {
		Tarea coincidente = nuevaTarea();
		Tarea noCoincidente = nuevaTarea();
		noCoincidente.setEstado(Estado.COMPLETADA);
		when(tareaRepository.buscarPorTexto("prueba"))
				.thenReturn(new ArrayList<>(List.of(coincidente, noCoincidente)));

		List<Tarea> resultado = tareaService.listar(
				Estado.PENDIENTE,
				Prioridad.MEDIA,
				" prueba ",
				null);

		assertEquals(List.of(coincidente), resultado);
		verify(tareaRepository).buscarPorTexto("prueba");
	}

	@Test
	void listarDebeFiltrarPorEstado() {
		Tarea tarea = nuevaTarea();
		when(tareaRepository.findByEstado(Estado.PENDIENTE))
				.thenReturn(new ArrayList<>(List.of(tarea)));

		List<Tarea> resultado = tareaService.listar(
				Estado.PENDIENTE,
				null,
				null,
				null);

		assertEquals(List.of(tarea), resultado);
		verify(tareaRepository).findByEstado(Estado.PENDIENTE);
	}

	@Test
	void listarDebeFiltrarPorPrioridad() {
		Tarea tarea = nuevaTarea();
		when(tareaRepository.findByPrioridad(Prioridad.ALTA))
				.thenReturn(new ArrayList<>(List.of(tarea)));

		List<Tarea> resultado = tareaService.listar(
				null,
				Prioridad.ALTA,
				null,
				null);

		assertEquals(List.of(tarea), resultado);
		verify(tareaRepository).findByPrioridad(Prioridad.ALTA);
	}

	@Test
	void listarDebeObtenerTodasLasTareas() {
		Tarea tarea = nuevaTarea();
		when(tareaRepository.findAll()).thenReturn(new ArrayList<>(List.of(tarea)));

		List<Tarea> resultado = tareaService.listar(null, null, null, null);

		assertEquals(List.of(tarea), resultado);
		verify(tareaRepository).findAll();
	}

	@Test
	void listarConTextoEnBlancoDebeIgnorarElTexto() {
		Tarea tarea = nuevaTarea();
		when(tareaRepository.findByEstadoAndPrioridad(
				Estado.PENDIENTE,
				Prioridad.ALTA)).thenReturn(new ArrayList<>(List.of(tarea)));

		List<Tarea> resultado = tareaService.listar(
				Estado.PENDIENTE,
				Prioridad.ALTA,
				" ",
				null);

		assertEquals(List.of(tarea), resultado);
		verify(tareaRepository).findByEstadoAndPrioridad(
				Estado.PENDIENTE,
				Prioridad.ALTA);
		verify(tareaRepository, never()).buscarPorTexto(any());
	}

	@Test
	void listarPorTextoSinFiltrosDebeDevolverTodasLasCoincidencias() {
		Tarea tarea = nuevaTarea();
		when(tareaRepository.buscarPorTexto("prueba"))
				.thenReturn(new ArrayList<>(List.of(tarea)));

		List<Tarea> resultado = tareaService.listar(null, null, " prueba ", null);

		assertEquals(List.of(tarea), resultado);
		verify(tareaRepository).buscarPorTexto("prueba");
	}

	@Test
	void listarPorTextoConPrioridadDebeAplicarElFiltro() {
		Tarea coincidente = nuevaTarea();
		Tarea noCoincidente = nuevaTarea();
		noCoincidente.setPrioridad(Prioridad.BAJA);
		when(tareaRepository.buscarPorTexto("prueba"))
				.thenReturn(new ArrayList<>(List.of(coincidente, noCoincidente)));

		List<Tarea> resultado = tareaService.listar(
				null,
				Prioridad.MEDIA,
				"prueba",
				null);

		assertEquals(List.of(coincidente), resultado);
		verify(tareaRepository).buscarPorTexto("prueba");
	}

	@Test
	void listarDebeOrdenarPorTitulo() {
		Tarea segunda = nuevaTarea(
				"Zeta",
				null,
				LocalDateTime.now(),
				LocalDateTime.now());
		Tarea primera = nuevaTarea(
				"Alfa",
				null,
				LocalDateTime.now(),
				LocalDateTime.now());
		when(tareaRepository.findAll())
				.thenReturn(new ArrayList<>(List.of(segunda, primera)));

		List<Tarea> resultado = tareaService.listar(null, null, null, "titulo");

		assertEquals(List.of(primera, segunda), resultado);
		verify(tareaRepository).findAll();
	}

	@Test
	void listarDebeOrdenarPorFechaLimite() {
		Tarea sinFecha = nuevaTarea(
				"Tarea sin fecha",
				null,
				LocalDateTime.now(),
				LocalDateTime.now());
		Tarea fechaPosterior = nuevaTarea(
				"Fecha posterior",
				LocalDate.now().plusDays(2),
				LocalDateTime.now(),
				LocalDateTime.now());
		Tarea fechaAnterior = nuevaTarea(
				"Fecha anterior",
				LocalDate.now().plusDays(1),
				LocalDateTime.now(),
				LocalDateTime.now());
		when(tareaRepository.findAll()).thenReturn(new ArrayList<>(
				List.of(sinFecha, fechaPosterior, fechaAnterior)));

		List<Tarea> resultado = tareaService.listar(
				null,
				null,
				null,
				"fechaLimite");

		assertEquals(List.of(fechaAnterior, fechaPosterior, sinFecha), resultado);
		verify(tareaRepository).findAll();
	}

	@Test
	void listarDebeOrdenarPorFechaActualizacion() {
		LocalDateTime ahora = LocalDateTime.now();
		Tarea antigua = nuevaTarea(
				"Antigua",
				null,
				ahora,
				ahora.minusDays(1));
		Tarea reciente = nuevaTarea(
				"Reciente",
				null,
				ahora,
				ahora);
		when(tareaRepository.findAll())
				.thenReturn(new ArrayList<>(List.of(antigua, reciente)));

		List<Tarea> resultado = tareaService.listar(
				null,
				null,
				null,
				"fechaActualizacion");

		assertEquals(List.of(reciente, antigua), resultado);
		verify(tareaRepository).findAll();
	}

	@Test
	void listarDebeUsarOrdenPredeterminadoParaOrdenDesconocido() {
		LocalDateTime ahora = LocalDateTime.now();
		Tarea antigua = nuevaTarea(
				"Antigua",
				null,
				ahora.minusDays(1),
				ahora);
		Tarea reciente = nuevaTarea(
				"Reciente",
				null,
				ahora,
				ahora);
		when(tareaRepository.findAll())
				.thenReturn(new ArrayList<>(List.of(antigua, reciente)));

		List<Tarea> resultado = tareaService.listar(null, null, null, "desconocido");

		assertEquals(List.of(reciente, antigua), resultado);
		verify(tareaRepository).findAll();
	}

	@Test
	void listarDebeOrdenarPorFechaCreacionConOrdenEnBlanco() {
		LocalDateTime ahora = LocalDateTime.now();
		Tarea antigua = nuevaTarea(
				"Antigua",
				null,
				ahora.minusDays(1),
				ahora);
		Tarea reciente = nuevaTarea(
				"Reciente",
				null,
				ahora,
				ahora);
		when(tareaRepository.findAll())
				.thenReturn(new ArrayList<>(List.of(antigua, reciente)));

		List<Tarea> resultado = tareaService.listar(null, null, null, " ");

		assertEquals(List.of(reciente, antigua), resultado);
		verify(tareaRepository).findAll();
	}

	@Test
	void crearDebeAceptarSolicitudSinFechaLimite() {
		TareaRequest solicitud = new TareaRequest(
				"Tarea",
				null,
				null,
				null,
				null);
		when(tareaRepository.save(any(Tarea.class)))
				.thenAnswer(invocacion -> invocacion.getArgument(0));

		Tarea resultado = tareaService.crear(solicitud);

		assertEquals(null, resultado.getFechaLimite());
		verify(tareaRepository).save(resultado);
	}

	@Test
	void eliminarDebeEliminarTareaEncontrada() {
		Tarea tarea = nuevaTarea();
		when(tareaRepository.findById(1L)).thenReturn(Optional.of(tarea));

		tareaService.eliminar(1L);

		verify(tareaRepository).findById(1L);
		verify(tareaRepository).delete(tarea);
		verify(tareaRepository, never()).save(any());
	}

	@Test
	void eliminarDebeLanzarExcepcionCuandoNoExiste() {
		when(tareaRepository.findById(99L)).thenReturn(Optional.empty());

		assertThrows(
				TareaNoEncontradaException.class,
				() -> tareaService.eliminar(99L));

		verify(tareaRepository).findById(99L);
		verify(tareaRepository, never()).delete(any());
		verify(tareaRepository, never()).save(any());
	}

	@Test
	void actualizarDebeActualizarLosCamposDeLaTarea() {
		Tarea tarea = nuevaTarea();
		TareaRequest solicitud = new TareaRequest(
				"Nuevo título",
				"Nueva descripción",
				Estado.EN_PROGRESO,
				Prioridad.ALTA,
				LocalDate.now().plusDays(1));
		when(tareaRepository.findById(1L)).thenReturn(Optional.of(tarea));
		when(tareaRepository.save(tarea)).thenReturn(tarea);

		Tarea resultado = tareaService.actualizar(1L, solicitud);

		assertEquals("Nuevo título", resultado.getTitulo());
		assertEquals("Nueva descripción", resultado.getDescripcion());
		assertEquals(Estado.EN_PROGRESO, resultado.getEstado());
		assertEquals(Prioridad.ALTA, resultado.getPrioridad());
		assertEquals(LocalDate.now().plusDays(1), resultado.getFechaLimite());
	}

	@Test
	void actualizarDebeRechazarFechaLimiteAnteriorAHoy() {
		Tarea tarea = nuevaTarea(LocalDate.now().plusDays(1));
		TareaRequest solicitud = new TareaRequest(
				"Nuevo título",
				null,
				null,
				null,
				LocalDate.now().minusDays(1));
		when(tareaRepository.findById(1L)).thenReturn(Optional.of(tarea));

		IllegalArgumentException excepcion = assertThrows(
				IllegalArgumentException.class,
				() -> tareaService.actualizar(1L, solicitud));

		assertEquals(
				"La fecha límite no puede ser anterior a la fecha actual",
				excepcion.getMessage());
		assertEquals("Tarea", tarea.getTitulo());
		assertEquals(LocalDate.now().plusDays(1), tarea.getFechaLimite());
		verify(tareaRepository, never()).save(any());
	}

	@Test
	void actualizarDebeAceptarEdicionSinFechaLimiteEnSolicitud() {
		Tarea tarea = nuevaTarea(LocalDate.now().minusDays(1));
		TareaRequest solicitud = new TareaRequest(
				"Nuevo título",
				null,
				null,
				null,
				null);
		when(tareaRepository.findById(1L)).thenReturn(Optional.of(tarea));
		when(tareaRepository.save(tarea)).thenReturn(tarea);

		Tarea resultado = tareaService.actualizar(1L, solicitud);

		assertEquals("Nuevo título", resultado.getTitulo());
		assertEquals(null, resultado.getFechaLimite());
		verify(tareaRepository).save(tarea);
	}

	@Test
	void actualizarDebeAceptarMismaFechaLimitePasada() {
		LocalDate fechaPasada = LocalDate.now().minusDays(1);
		Tarea tarea = nuevaTarea(fechaPasada);
		TareaRequest solicitud = new TareaRequest(
				"Nuevo título",
				null,
				null,
				null,
				fechaPasada);
		when(tareaRepository.findById(1L)).thenReturn(Optional.of(tarea));
		when(tareaRepository.save(tarea)).thenReturn(tarea);

		Tarea resultado = tareaService.actualizar(1L, solicitud);

		assertEquals(fechaPasada, resultado.getFechaLimite());
		verify(tareaRepository).save(tarea);
	}

	@Test
	void actualizarDebeAceptarFechaLimiteDeHoy() {
		Tarea tarea = nuevaTarea(LocalDate.now().plusDays(1));
		TareaRequest solicitud = new TareaRequest(
				"Tarea",
				null,
				null,
				null,
				LocalDate.now());
		when(tareaRepository.findById(1L)).thenReturn(Optional.of(tarea));
		when(tareaRepository.save(tarea)).thenReturn(tarea);

		Tarea resultado = tareaService.actualizar(1L, solicitud);

		assertEquals(LocalDate.now(), resultado.getFechaLimite());
		verify(tareaRepository).save(tarea);
	}

	@Test
	void actualizarDebeAceptarFechaLimiteFutura() {
		Tarea tarea = nuevaTarea(LocalDate.now());
		TareaRequest solicitud = new TareaRequest(
				"Tarea",
				null,
				null,
				null,
				LocalDate.now().plusDays(1));
		when(tareaRepository.findById(1L)).thenReturn(Optional.of(tarea));
		when(tareaRepository.save(tarea)).thenReturn(tarea);

		Tarea resultado = tareaService.actualizar(1L, solicitud);

		assertEquals(LocalDate.now().plusDays(1), resultado.getFechaLimite());
		verify(tareaRepository).save(tarea);
	}

	private Tarea nuevaTarea() {
		return nuevaTarea(null);
	}

	private Tarea nuevaTarea(LocalDate fechaLimite) {
		return nuevaTarea(
				"Tarea",
				fechaLimite,
				LocalDateTime.now(),
				LocalDateTime.now());
	}

	private Tarea nuevaTarea(
			String titulo,
			LocalDate fechaLimite,
			LocalDateTime fechaCreacion,
			LocalDateTime fechaActualizacion) {
		Tarea tarea = new Tarea(
				titulo,
				null,
				Estado.PENDIENTE,
				Prioridad.MEDIA,
				fechaLimite);
		tarea.setId(1L);
		tarea.setFechaCreacion(fechaCreacion);
		tarea.setFechaActualizacion(fechaActualizacion);
		return tarea;
	}
}
