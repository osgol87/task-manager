package com.gestortareas.tareas.exception;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(TareaNoEncontradaException.class)
	public ResponseEntity<Map<String, Object>> manejarTareaNoEncontrada(
			TareaNoEncontradaException excepcion) {
		Map<String, Object> respuesta = new LinkedHashMap<>();
		respuesta.put("mensaje", excepcion.getMessage());
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(respuesta);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> manejarValidacion(
			MethodArgumentNotValidException excepcion) {
		Map<String, String> errores = new LinkedHashMap<>();

		for (FieldError error : excepcion.getBindingResult().getFieldErrors()) {
			errores.put(error.getField(), error.getDefaultMessage());
		}

		Map<String, Object> respuesta = new LinkedHashMap<>();
		respuesta.put("mensaje", "Los datos enviados no son válidos");
		respuesta.put("errores", errores);
		return ResponseEntity.badRequest().body(respuesta);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, Object>> manejarSolicitudNoLegible(
			HttpMessageNotReadableException excepcion) {
		Map<String, Object> respuesta = new LinkedHashMap<>();
		respuesta.put("mensaje", "El cuerpo de la solicitud no tiene un formato JSON válido");
		return ResponseEntity.badRequest().body(respuesta);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<Map<String, Object>> manejarArgumentoInvalido(
			IllegalArgumentException excepcion) {
		Map<String, Object> respuesta = new LinkedHashMap<>();
		respuesta.put("mensaje", excepcion.getMessage());
		return ResponseEntity.badRequest().body(respuesta);
	}
}
